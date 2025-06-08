.PHONY: build run test clean all format preview help coverage test-coverage

build:
	mvn spotless:check
	$(MAKE) coverage
	mvn clean package -DskipTests

test:
	mvn test -Dtestfx.robot=glass -Dglass.platform=Monocle -Dmonocle.platform=Headless -Dprism.order=sw

coverage:
	mvn clean test jacoco:report -Dtestfx.robot=glass -Dglass.platform=Monocle -Dmonocle.platform=Headless -Dprism.order=sw
	@echo "Coverage report generated at: target/site/jacoco/index.html"

run:
	java -jar target/app-1.0-SNAPSHOT.jar

clean:
	mvn clean

format:
	mvn spotless:apply

preview:
	mvn javafx:run

all: format build run

help:
	@echo ""
	@echo "\033[1;34mCTF-LMS Makefile\033[0m"
	@echo "────────────────────────────────────"
	@echo " make format          → format all .java file"
	@echo " make preview         → run the gui only"
	@echo " make test            → run test only"
	@echo " make coverage        → run test with coverage report"
	@echo " make test-coverage   → run coverage and open report"
	@echo " make build           → compile only (no tests)"
	@echo " make build-with-tests→ compile and run tests"
	@echo " make package         → create jar after coverage"
	@echo " make clean           → remove current build artifacts"
	@echo " make run             → run the builded jar"
	@echo " make all             → format, coverage, and package (tests run once)"
	@echo " make help            → this message"
	@echo ""