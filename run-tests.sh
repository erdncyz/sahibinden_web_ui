#!/bin/bash

# AccuWeather Test Automation Runner Script
# This script helps to run tests in different configurations

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Function to check prerequisites
check_prerequisites() {
    print_status "Checking prerequisites..."
    
    # Check Java
    if ! command -v java &> /dev/null; then
        print_error "Java is not installed or not in PATH"
        exit 1
    fi
    
    # Check Maven
    if ! command -v mvn &> /dev/null; then
        print_error "Maven is not installed or not in PATH"
        exit 1
    fi
    
    # Check Docker
    if ! command -v docker &> /dev/null; then
        print_error "Docker is not installed or not in PATH"
        exit 1
    fi
    
    # Check Docker Compose
    if ! command -v docker-compose &> /dev/null; then
        print_error "Docker Compose is not installed or not in PATH"
        exit 1
    fi
    
    print_success "All prerequisites are met"
}

# Function to setup environment
setup_environment() {
    print_status "Setting up environment..."
    
    # Create necessary directories
    mkdir -p apk reports screenshots
    
    # Check if APK exists
    if [ ! -f "apk/accuweather.apk" ]; then
        print_warning "AccuWeather APK not found in apk/ directory"
        print_warning "Please place the APK file in apk/accuweather.apk"
    fi
    
    # Check environment variables
    if [ -z "$ACCUWEATHER_API_KEY" ]; then
        print_warning "ACCUWEATHER_API_KEY environment variable is not set"
        print_warning "Please set it with: export ACCUWEATHER_API_KEY='your-api-key'"
    fi
    
    print_success "Environment setup completed"
}

# Function to start Docker services
start_docker_services() {
    print_status "Starting Docker services..."
    
    # Start infrastructure services
    docker-compose up -d jenkins appium1 appium2 emulator1 emulator2
    
    # Wait for services to be ready
    print_status "Waiting for services to be ready..."
    sleep 60
    
    # Check if services are running
    docker-compose ps
    
    print_success "Docker services started"
}

# Function to wait for emulators
wait_for_emulators() {
    print_status "Waiting for Android emulators to be ready..."
    
    # Wait for emulator 1
    timeout 300 bash -c 'until adb devices | grep -q "emulator-5554"; do sleep 10; done' || {
        print_error "Emulator 1 (5554) did not start within 5 minutes"
        exit 1
    }
    
    # Wait for emulator 2
    timeout 300 bash -c 'until adb devices | grep -q "emulator-5556"; do sleep 10; done' || {
        print_error "Emulator 2 (5556) did not start within 5 minutes"
        exit 1
    }
    
    print_success "Both emulators are ready"
}

# Function to install APK
install_apk() {
    print_status "Installing AccuWeather APK on emulators..."
    
    if [ -f "apk/accuweather.apk" ]; then
        # Install on emulator 1
        adb -s emulator-5554 install apk/accuweather.apk || {
            print_warning "Failed to install APK on emulator 1"
        }
        
        # Install on emulator 2
        adb -s emulator-5556 install apk/accuweather.apk || {
            print_warning "Failed to install APK on emulator 2"
        }
        
        print_success "APK installation completed"
    else
        print_warning "APK file not found, skipping installation"
    fi
}

# Function to run tests
run_tests() {
    local test_type=$1
    
    print_status "Running tests: $test_type"
    
    case $test_type in
        "all")
            print_status "Running all tests..."
            mvn clean test
            ;;
        "case1")
            print_status "Running Case 1 test..."
            mvn test -Dtest=Case1Test
            ;;
        "case2")
            print_status "Running Case 2 test..."
            mvn test -Dtest=Case2Test
            ;;
        "parallel")
            print_status "Running tests in parallel..."
            mvn test -DsuiteXmlFile=src/test/resources/testng.xml
            ;;
        *)
            print_error "Unknown test type: $test_type"
            print_status "Available options: all, case1, case2, parallel"
            exit 1
            ;;
    esac
    
    print_success "Tests completed"
}

# Function to generate reports
generate_reports() {
    print_status "Generating test reports..."
    
    # Generate Allure report
    mvn allure:report || {
        print_warning "Failed to generate Allure report"
    }
    
    # Copy reports
    cp -r target/allure-results/* reports/ 2>/dev/null || true
    cp -r target/site/allure-maven-plugin/* reports/ 2>/dev/null || true
    
    print_success "Reports generated in reports/ directory"
}

# Function to send reports
send_reports() {
    print_status "Sending test reports..."
    
    # Start the application if not running
    if ! curl -f http://localhost:8080/actuator/health &> /dev/null; then
        print_status "Starting test automation application..."
        docker-compose up -d test-automation
        sleep 30
    fi
    
    # Send report via API
    curl -X POST http://localhost:8080/api/reports/complete \
        -H "Content-Type: application/json" \
        -d '[]' || {
        print_warning "Failed to send report via API"
    }
    
    print_success "Reports sent"
}

# Function to cleanup
cleanup() {
    print_status "Cleaning up..."
    
    # Stop Docker services
    docker-compose down -v || {
        print_warning "Failed to stop Docker services"
    }
    
    print_success "Cleanup completed"
}

# Function to show help
show_help() {
    echo "AccuWeather Test Automation Runner"
    echo ""
    echo "Usage: $0 [OPTIONS] [TEST_TYPE]"
    echo ""
    echo "Options:"
    echo "  -h, --help          Show this help message"
    echo "  -s, --setup         Setup environment only"
    echo "  -c, --cleanup       Cleanup after tests"
    echo "  -r, --reports       Generate reports only"
    echo "  -d, --docker        Start Docker services only"
    echo ""
    echo "Test Types:"
    echo "  all                 Run all tests"
    echo "  case1               Run Case 1 test only"
    echo "  case2               Run Case 2 test only"
    echo "  parallel            Run tests in parallel"
    echo ""
    echo "Examples:"
    echo "  $0 all              # Run all tests"
    echo "  $0 -d               # Start Docker services only"
    echo "  $0 -r               # Generate reports only"
    echo "  $0 case1 -c         # Run Case 1 and cleanup"
}

# Main function
main() {
    local setup_only=false
    local cleanup_after=false
    local reports_only=false
    local docker_only=false
    local test_type="all"
    
    # Parse arguments
    while [[ $# -gt 0 ]]; do
        case $1 in
            -h|--help)
                show_help
                exit 0
                ;;
            -s|--setup)
                setup_only=true
                shift
                ;;
            -c|--cleanup)
                cleanup_after=true
                shift
                ;;
            -r|--reports)
                reports_only=true
                shift
                ;;
            -d|--docker)
                docker_only=true
                shift
                ;;
            *)
                test_type=$1
                shift
                ;;
        esac
    done
    
    # Execute based on options
    if [ "$setup_only" = true ]; then
        check_prerequisites
        setup_environment
        exit 0
    fi
    
    if [ "$docker_only" = true ]; then
        check_prerequisites
        setup_environment
        start_docker_services
        wait_for_emulators
        install_apk
        exit 0
    fi
    
    if [ "$reports_only" = true ]; then
        generate_reports
        send_reports
        exit 0
    fi
    
    # Full test execution
    check_prerequisites
    setup_environment
    start_docker_services
    wait_for_emulators
    install_apk
    run_tests "$test_type"
    generate_reports
    send_reports
    
    if [ "$cleanup_after" = true ]; then
        cleanup
    fi
    
    print_success "Test execution completed successfully!"
}

# Run main function with all arguments
main "$@"
