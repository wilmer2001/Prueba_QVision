# Feature: Registro de Usuario - Bon-bonite
# ESC-001 y ESC-007

Feature: Registro de Usuario
  Como cliente potencial de Bon-bonite
  Quiero poder registrarme en el sitio web
  Para acceder a la tienda y realizar compras

  Background:
    Given el usuario se encuentra en la pagina de Mi Cuenta de Bon-bonite

  @registro @exitoso @ESC-001
  Scenario: Registro exitoso de nuevo usuario
    When el usuario completa el formulario de registro con los siguientes datos:
      | cedula     | 123456789           |
      | nombres    | Juan                |
      | apellidos  | Perez               |
      | email      | juan.perez@test.com |
      | password   | Test1234*           |
      | confirmar  | Test1234*           |
    And el usuario acepta el tratamiento de datos personales
    And el usuario hace clic en el boton Registrarme
    Then el sistema muestra un mensaje de bienvenida al usuario
    And el usuario queda autenticado en el sistema

  @registro @fallido @ESC-007
  Scenario: Registro fallido con contraseñas que no coinciden
    When el usuario completa el formulario de registro con los siguientes datos:
      | cedula     | 987654321           |
      | nombres    | Maria               |
      | apellidos  | Lopez               |
      | email      | maria.lopez@test.com|
      | password   | Test1234*           |
      | confirmar  | Diferente1*         |
    And el usuario acepta el tratamiento de datos personales
    And el usuario hace clic en el boton Registrarme
    Then el sistema muestra el mensaje de error "Las contraseñas no coinciden"
    And el usuario no es registrado en el sistema
