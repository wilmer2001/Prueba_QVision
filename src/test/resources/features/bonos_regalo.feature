# Feature: Bonos de Regalo - Bon-bonite
# ESC-006

Feature: Bonos de Regalo
  Como usuario del sitio Bon-bonite
  Quiero poder acceder al modulo de Bonos de regalo
  Para explorar las opciones de regalo disponibles

  Background:
    Given el usuario se encuentra en la pagina principal de Bon-bonite

  @bonosRegalo @navegacion @ESC-006
  Scenario: Navegacion exitosa al modulo de Bonos de regalo
    When el usuario hace clic en la opcion "Bonos de regalo" del menu
    Then el sistema carga la pagina de Bonos de regalo
    And se muestra la informacion sobre los bonos disponibles

  @bonosRegalo @contenido
  Scenario: Verificacion del contenido de la pagina de Bonos de regalo
    When el usuario hace clic en la opcion "Bonos de regalo" del menu
    Then el sistema carga la pagina de Bonos de regalo
    And el titulo de la pagina contiene "Bonos"
