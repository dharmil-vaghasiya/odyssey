# Odyssey — common test commands.
#
#   make journey            run every end-to-end journey
#   make smoke              run the smoke suite
#   make regression         run the full regression suite
#   make j01                run a single journey by id (see .journey-map)
#   make report             build + open the Allure HTML report
#   make ci-journey         compile, run all journeys, build a single report
#
# Override the environment per call:  make journey ENV=dev

ENV   ?= staging
SUITE ?= testng-regression.xml

JOURNEY_MAP := .journey-map

.PHONY: compile smoke regression journey ci-journey report serve clean

# Clean, run every journey, then build + open the Allure report — all in one.
journey-all: clean journey serve

# One command for CI / "everything in one place": compile, run every journey, then
# build a single self-contained Allure HTML report. The leading `-` on the test step
# lets the report build even when journeys fail, so failures stay visible.
# Open: target/site/allure-maven-plugin/index.html
ci-journey:
	mvn compile test-compile
	-mvn test -Dtestng.suite=src/test/resources/testng/testng-journeys.xml -Denv=$(ENV)
	mvn io.qameta.allure:allure-maven:report
	@echo "Allure report: target/site/allure-maven-plugin/index.html"

compile:
	mvn compile test-compile

smoke:
	mvn test -Dtestng.suite=src/test/resources/testng/testng-smoke.xml -Denv=$(ENV)

regression:
	mvn test -Dtestng.suite=src/test/resources/testng/testng-regression.xml -Denv=$(ENV)

journey:
	mvn test -Dtestng.suite=src/test/resources/testng/testng-journeys.xml -Denv=$(ENV)

report:
	mvn io.qameta.allure:allure-maven:report
	@echo "Allure report: target/site/allure-maven-plugin/index.html"

serve:
	mvn io.qameta.allure:allure-maven:serve

clean:
	mvn clean

# Run one journey against the dev environment:  make j01-dev
j%-dev:
	@KEY=$$(echo $@ | sed 's/-dev$$//'); \
	CLASS=$$(grep "^$$KEY=" $(JOURNEY_MAP) | cut -d= -f2-); \
	test -n "$$CLASS" || (echo "Unknown journey: $$KEY. Add it to $(JOURNEY_MAP)."; exit 1); \
	mvn test -Dtest=$$CLASS -Denv=dev

# Run one journey by id, e.g. `make j01` (uses ENV, default staging).
j%:
	@CLASS=$$(grep "^$@=" $(JOURNEY_MAP) | cut -d= -f2-); \
	test -n "$$CLASS" || (echo "Unknown journey: $@. Add it to $(JOURNEY_MAP)."; exit 1); \
	mvn test -Dtest=$$CLASS -Denv=$(ENV)
