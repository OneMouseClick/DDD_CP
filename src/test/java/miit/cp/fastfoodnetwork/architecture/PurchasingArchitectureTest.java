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
}
