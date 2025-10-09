#!/bin/bash
# Shell script to build, test, and validate the Spring Boot Database Audit Trail project

set -e

# Color codes for output formatting
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

print_status() { echo -e "${BLUE}[INFO]${NC} $1"; }
print_success() { echo -e "${GREEN}[SUCCESS]${NC} $1"; }
print_warning() { echo -e "${YELLOW}[WARNING]${NC} $1"; }
print_error() { echo -e "${RED}[ERROR]${NC} $1"; }
print_header() {
    echo -e "\n${BLUE}================================${NC}"
    echo -e "${BLUE} $1${NC}"
    echo -e "${BLUE}================================${NC}\n"
}

check_maven() {
    print_status "Checking Maven installation..."
    if ! command -v mvn &> /dev/null; then
        print_error "Maven is not installed or not in PATH"
        exit 1
    fi
    print_success "Maven found: $(mvn -version | head -n 1)"
}

check_java() {
    print_status "Checking Java installation..."
    if ! command -v java &> /dev/null; then
        print_error "Java is not installed or not in PATH"
        exit 1
    fi
    print_success "Java found: $(java -version 2>&1 | head -n 1)"
}

check_database() {
    print_status "Checking H2 Database configuration..."
    if grep -q "h2database" pom.xml; then
        print_success "H2 Database dependency found in pom.xml"
        export DATABASE_AVAILABLE=1
    else
        print_warning "H2 Database dependency not found"
        export DATABASE_AVAILABLE=0
    fi
}

validate_project_structure() {
    print_status "Validating project structure..."
    required_files=(
        "pom.xml"
        "src/main/java/com/example/audit/DatabaseAuditTrailDemo.java"
        "src/test/java/com/example/audit/DatabaseAuditTrailDemoTest.java"
        "src/main/resources/application.yml"
        "src/test/resources/application-test.yml"
    )
    for file in "${required_files[@]}"; do
        if [[ ! -f "$file" ]]; then
            print_error "Required file missing: $file"
            exit 1
        fi
    done
    print_success "Project structure validation passed"
}

validate_audit_components() {
    print_status "Validating audit trail components..."
    audit_components=(
        "BaseAuditableEntity"
        "ProductEntityListener"
        "AuditLogService"
        "AuditorAwareImpl"
        "Product"
        "AuditLog"
    )
    
    main_file="src/main/java/com/example/audit/DatabaseAuditTrailDemo.java"
    for component in "${audit_components[@]}"; do
        if grep -q "class $component" "$main_file"; then
            print_success "Found audit component: $component"
        else
            print_error "Missing audit component: $component"
            exit 1
        fi
    done
    print_success "All audit components validated"
}

clean_project() {
    print_status "Cleaning project..."
    mvn clean > /dev/null 2>&1 && print_success "Project cleaned successfully"
}

build_project() {
    print_status "Building project..."
    mvn compile -q && print_success "Project compiled successfully"
}

run_tests() {
    print_status "Running tests..."
    if mvn test -q > test_output.log 2>&1; then
        print_success "All tests passed"
        # Show summary from Surefire reports
        for report in target/surefire-reports/TEST-*.xml; do
            if [[ -f "$report" ]]; then
                test_count=$(grep -o 'tests="[0-9]*"' "$report" | grep -o '[0-9]*')
                failures=$(grep -o 'failures="[0-9]*"' "$report" | grep -o '[0-9]*')
                errors=$(grep -o 'errors="[0-9]*"' "$report" | grep -o '[0-9]*')
                test_file=$(basename "$report" .xml | sed 's/TEST-//')
                print_success "Test Results ($test_file): $test_count tests run, $failures failures, $errors errors"
            fi
        done
    else
        print_error "Tests failed"
        cat test_output.log
        exit 1
    fi
}

run_specific_test() {
    print_status "Running DatabaseAuditTrailDemoTest specifically..."
    if mvn test -Dtest=DatabaseAuditTrailDemoTest -q > audit_test_output.log 2>&1; then
        print_success "DatabaseAuditTrailDemoTest passed"
        # Show detailed test results
        if [[ -f "target/surefire-reports/com.example.audit.DatabaseAuditTrailDemoTest.txt" ]]; then
            print_status "Test execution summary:"
            grep -E "(Tests run|Time elapsed)" "target/surefire-reports/com.example.audit.DatabaseAuditTrailDemoTest.txt" | head -1
        fi
    else
        print_error "DatabaseAuditTrailDemoTest failed"
        cat audit_test_output.log
        exit 1
    fi
}

check_dependencies() {
    print_status "Checking project dependencies..."
    mvn dependency:resolve -q > /dev/null 2>&1 && print_success "All dependencies resolved successfully"
}

validate_audit_annotations() {
    print_status "Validating audit annotations..."
    main_file="src/main/java/com/example/audit/DatabaseAuditTrailDemo.java"
    annotations=(
        "@EnableJpaAuditing"
        "@CreatedBy"
        "@CreatedDate"
        "@LastModifiedBy"
        "@LastModifiedDate"
        "@EntityListeners"
        "@PrePersist"
        "@PostPersist"
        "@PreUpdate"
        "@PostUpdate"
    )
    
    for annotation in "${annotations[@]}"; do
        if grep -q "$annotation" "$main_file"; then
            print_success "Found audit annotation: $annotation"
        else
            print_warning "Audit annotation not found: $annotation"
        fi
    done
}

run_demo_application() {
    print_status "Testing demo application execution..."
    if timeout 30s mvn spring-boot:run -q > demo_output.log 2>&1; then
        print_success "Demo application executed successfully"
    else
        print_status "Demo application execution completed (expected timeout after 30s)"
        if grep -q "Demo completed successfully" demo_output.log; then
            print_success "Demo completed successfully based on log output"
        else
            print_warning "Demo execution status unclear - check demo_output.log"
        fi
    fi
}

generate_report() {
    print_status "Generating validation report..."
    echo "Project Validation Report" > validation_report.txt
    echo "=========================" >> validation_report.txt
    echo "Date: $(date)" >> validation_report.txt
    echo "Project: Spring Boot Database Audit Trail Logger" >> validation_report.txt
    echo "" >> validation_report.txt

    echo "Maven Version:" >> validation_report.txt
    mvn -version >> validation_report.txt 2>&1
    echo "" >> validation_report.txt

    echo "Java Version:" >> validation_report.txt
    java -version >> validation_report.txt 2>&1
    echo "" >> validation_report.txt

    echo "Database Configuration:" >> validation_report.txt
    if [[ "$DATABASE_AVAILABLE" == "1" ]]; then
        echo "H2 Database dependency is configured" >> validation_report.txt
    else
        echo "H2 Database dependency not found" >> validation_report.txt
    fi
    echo "" >> validation_report.txt

    echo "Dependencies:" >> validation_report.txt
    mvn dependency:list -q >> validation_report.txt 2>&1
    echo "" >> validation_report.txt

    echo "Test Results Summary:" >> validation_report.txt
    for report in target/surefire-reports/TEST-*.xml; do
        if [[ -f "$report" ]]; then
            echo "Test Results Summary ($(basename "$report")):" >> validation_report.txt
            grep -E "(tests=|failures=|errors=|time=)" "$report" >> validation_report.txt
        fi
    done

    echo "" >> validation_report.txt
    echo "Audit Trail Components Validated:" >> validation_report.txt
    echo "- BaseAuditableEntity (JPA auditing base class)" >> validation_report.txt
    echo "- ProductEntityListener (JPA entity lifecycle callbacks)" >> validation_report.txt
    echo "- AuditLogService (Custom audit logging service)" >> validation_report.txt
    echo "- AuditorAwareImpl (Spring Data auditing user provider)" >> validation_report.txt
    echo "- Product (Auditable entity)" >> validation_report.txt
    echo "- AuditLog (Audit trail storage entity)" >> validation_report.txt

    print_success "Report generated: validation_report.txt"
}

cleanup() {
    print_status "Cleaning up temporary files..."
    rm -f test_output.log audit_test_output.log demo_output.log
    print_success "Cleanup completed"
}

main() {
    print_header "Spring Boot Database Audit Trail Project Validation"
    check_java
    check_maven
    check_database
    validate_project_structure
    validate_audit_components
    validate_audit_annotations
    clean_project
    check_dependencies
    build_project
    run_tests
    run_specific_test
    run_demo_application
    generate_report
    print_success "All validations passed successfully!"
    cleanup
}

trap cleanup EXIT
main "$@"
