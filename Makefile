.PHONY: all help

all:
	mvn clean install

help:
	@echo ""
	@echo "\033[1;34mCTF-LMS Makefile\033[0m"
	@echo "Please see the app folder"
	@echo "────────────────────────────────────"
	@echo " make all           → build all modules"
	@echo " make help          → this message"
	@echo ""
