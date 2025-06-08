.PHONY: build run test clean all format preview help

build:
	mvn spotless:check
	mvn clean package -DskipTests

test:
	mvn test -Dtestfx.robot=glass -Dglass.platform=Monocle -Dmonocle.platform=Headless -Dprism.order=sw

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
	@echo " make format        → format all .java file"
	@echo " make preview       → run the gui only"
	@echo " make test          → run test"
	@echo " make clean         → remove current build artifacts"
	@echo " make build         → build the project to a jar (fat one)"
	@echo " make run           → run the builded jar"
	@echo " make all           → format, test, build, and run"
	@echo " make help          → this message"
	@echo ""
