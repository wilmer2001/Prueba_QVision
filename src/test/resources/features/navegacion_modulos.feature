# Feature: Navegacion por Modulos - Bon-bonite
# ESC-003

Feature: Navegacion por Modulos de Categorias
  Como usuario del sitio Bon-bonite
  Quiero poder navegar por los diferentes modulos del menu
  Para explorar los productos disponibles en cada categoria

  Background:
    Given el usuario se encuentra en la pagina principal de Bon-bonite

  @navegacion @modulos @ESC-003
  Scenario Outline: Navegacion exitosa al modulo de categoria
    When el usuario hace clic en el modulo "<modulo>" del menu principal
    Then el sistema carga la pagina de la categoria "<modulo>"
    And se muestran productos en la pagina de categoria

    Examples:
      | modulo      |
      | Zapatos     |
      | Bolsos      |
      | Cinturones  |
      | Accesorios  |
      | Outlet      |

  @navegacion @pqrs
  Scenario: Navegacion al modulo de PQRS
    When el usuario hace clic en la opcion PQRS del menu
    Then el sistema carga la pagina de PQRS
    And se muestra el formulario de peticiones, quejas, reclamos y sugerencias
