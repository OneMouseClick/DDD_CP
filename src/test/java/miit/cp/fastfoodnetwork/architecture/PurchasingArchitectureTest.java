package miit.cp.fastfoodnetwork.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "miit.cp.fastfoodnetwork")
class PurchasingArchitectureTest {

    @ArchTest
    static final ArchRule domainIsIndependentOfInfrastructure =
            noClasses()
                    .that().resideInAPackage("..purchasing.domain..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "org.springframework..",
                            "jakarta.persistence..",
                            "java.sql..",
                            "..purchasing.application..",
                            "..purchasing.infrastructure..");

    @ArchTest
    static final ArchRule applicationDoesNotDependOnInfrastructure =
            noClasses()
                    .that().resideInAPackage("..purchasing.application..")
                    .should().dependOnClassesThat()
                    .resideInAPackage("..purchasing.infrastructure..");

    @ArchTest
    static final ArchRule webControllersDoNotAccessRepositoriesDirectly =
            noClasses()
                    .that().resideInAPackage("..purchasing.infrastructure.web..")
                    .should().dependOnClassesThat()
                    .resideInAPackage("..purchasing.infrastructure.repository..");

    @ArchTest
    static final ArchRule inventoryDomainIsIndependentOfInfrastructure =
            noClasses()
                    .that().resideInAPackage("..inventory.domain..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "org.springframework..",
                            "jakarta.persistence..",
                            "java.sql..",
                            "..inventory.application..",
                            "..inventory.infrastructure..");

    @ArchTest
    static final ArchRule inventoryApplicationDoesNotDependOnInfrastructure =
            noClasses()
                    .that().resideInAPackage("..inventory.application..")
                    .should().dependOnClassesThat()
                    .resideInAPackage("..inventory.infrastructure..");

    @ArchTest
    static final ArchRule inventoryWebControllersDoNotAccessRepositoriesDirectly =
            noClasses()
                    .that().resideInAPackage("..inventory.infrastructure.web..")
                    .should().dependOnClassesThat()
                    .resideInAPackage("..inventory.infrastructure.repository..");

    @ArchTest
    static final ArchRule ordersDomainIsIndependentOfInfrastructure =
            noClasses()
                    .that().resideInAPackage("..orders.domain..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "org.springframework..",
                            "jakarta.persistence..",
                            "java.sql..",
                            "..orders.application..",
                            "..orders.infrastructure..");

    @ArchTest
    static final ArchRule ordersApplicationDoesNotDependOnInfrastructure =
            noClasses()
                    .that().resideInAPackage("..orders.application..")
                    .should().dependOnClassesThat()
                    .resideInAPackage("..orders.infrastructure..");

    @ArchTest
    static final ArchRule ordersWebControllersDoNotAccessRepositoriesDirectly =
            noClasses()
                    .that().resideInAPackage("..orders.infrastructure.web..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "..orders.infrastructure.repository..",
                            "..orders.infrastructure.outbox..");

    @ArchTest
    static final ArchRule analyticsApplicationDoesNotDependOnInfrastructure =
            noClasses()
                    .that().resideInAPackage("..analytics.application..")
                    .should().dependOnClassesThat()
                    .resideInAPackage("..analytics.infrastructure..");

    @ArchTest
    static final ArchRule analyticsWebControllersDoNotAccessAdaptersDirectly =
            noClasses()
                    .that().resideInAPackage("..analytics.infrastructure.web..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "..analytics.infrastructure.clickhouse..",
                            "..analytics.infrastructure.outbox..");
}
