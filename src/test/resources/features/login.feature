# Feature: Login de Usuario - Bon-bonite
# ESC-002

Feature: Login de Usuario
  Como cliente registrado de Bon-bonite
  Quiero poder iniciar sesion en el sitio web
  Para acceder a mi cuenta y gestionar mis compras

  Background:
    Given el usuario accede al login de la Pagina

  @login @exitoso @ESC-002
  Scenario: Inicio de sesion exitoso con credenciales validas
    When el usuario ingresa su cedula "123456781" en el campo de usuario
    And el usuario ingresa su contrasena "123456QA2"
    And el usuario hace clic en el boton Iniciar Sesion
    Then el sistema autentica al usuario correctamente
    And el usuario es redirigido al panel de Mi Cuenta

  @login @fallido
  Scenario: Inicio de sesion fallido con contrasena incorrecta
    When el usuario ingresa su cedula "123456789" en el campo de usuario
    And el usuario ingresa su contrasena "ContraseñaWrong1"
    And el usuario hace clic en el boton Iniciar Sesion
    Then el sistema muestra un mensaje de error de credenciales incorrectas
    And el usuario permanece en la pagina de login
