# Feature: Mi Cuenta - Bon-bonite
# ESC-005

Feature: Mi Cuenta - Gestion del Perfil de Usuario
  Como cliente registrado de Bon-bonite
  Quiero poder gestionar los datos de mi cuenta
  Para mantener mi informacion actualizada

  Background:
    Given el usuario ha iniciado sesion con cedula "123456789" y contrasena "Test1234*"
    And el usuario se encuentra en el panel de Mi Cuenta

  @miCuenta @modificacion @ESC-005
  Scenario: Modificacion exitosa del email del usuario registrado
    When el usuario navega a la seccion Detalles de la cuenta
    And el usuario actualiza su email con "juan.updated@test.com"
    And el usuario hace clic en el boton Guardar cambios
    Then el sistema muestra un mensaje de actualizacion exitosa
    And el email del usuario queda actualizado a "juan.updated@test.com"

  @miCuenta @ordenes
  Scenario: Visualizacion del historial de pedidos
    When el usuario navega a la seccion Pedidos
    Then el sistema muestra el historial de pedidos del usuario
    And se visualiza el estado de cada pedido
