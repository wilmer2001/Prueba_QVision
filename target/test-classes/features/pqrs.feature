# Feature: Formulario PQRS - Bon-bonite
# ESC-004

Feature: Formulario PQRS
  Como cliente de Bon-bonite
  Quiero poder enviar una solicitud a traves del formulario PQRS
  Para comunicar peticiones, quejas, reclamos o sugerencias a la empresa

  Background:
    Given el usuario se encuentra en la pagina de PQRS de Bon-bonite

  @pqrs @exitoso @ESC-004
  Scenario: Envio exitoso del formulario PQRS
    When el usuario completa el formulario PQRS con los siguientes datos:
      | puntoVenta        | Virtual                                                    |
      | nombreCompleto    | Juan Perez Rodriguez                                       |
      | direccion         | Calle 10 20-30 Medellin                                    |
      | tipoDocumento     | CC                                                         |
      | numeroDocumento   | 123456789                                                  |
      | telefono          | 3001234567                                                 |
      | email             | juan.perez@test.com                                        |
      | tipo              | Consultas y solicitudes de información                     |
      | causal            | Operación no solicitada                                    |
      | descripcion       | Solicito informacion sobre disponibilidad de productos     |
    And el usuario marca el checkbox de consentimiento de datos
    And el usuario hace clic en el boton CREAR PQRS
    Then el sistema confirma el envio del formulario PQRS exitosamente

  @pqrs @fallido
  Scenario: Envio fallido del formulario PQRS con campos vacios
    When el usuario no completa ningun campo del formulario PQRS
    And el usuario hace clic en el boton CREAR PQRS
    Then el formulario PQRS no es enviado
