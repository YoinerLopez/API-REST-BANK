Feature: Accounts and transactions integration tests

  Background:
    * url baseUrl

  # ─── CUENTAS ──────────────────────────────────────────────────────────────

  Scenario: Create account - returns 201 with saldoDisponible equal to saldoInicial
    Given path '/cuentas'
    And request { numeroCuenta: 'IT-478758', tipoCuenta: 'Ahorros', saldoInicial: 2000.00, estado: true, clienteId: 'jose-lema-it' }
    When method POST
    Then status 201
    And match response.numeroCuenta == 'IT-478758'
    And match response.saldoDisponible == 2000.00
    And match response.saldoInicial == 2000.00

  Scenario: Create duplicate account - returns 409
    Given path '/cuentas'
    And request { numeroCuenta: 'IT-DUP-001', tipoCuenta: 'Ahorros', saldoInicial: 500.00, estado: true, clienteId: 'jose-lema-it' }
    When method POST
    Then status 201

    Given path '/cuentas'
    And request { numeroCuenta: 'IT-DUP-001', tipoCuenta: 'Corriente', saldoInicial: 100.00, estado: true, clienteId: 'otro-it' }
    When method POST
    Then status 409

  Scenario: Get account not found - returns 404
    Given path '/cuentas/NO-EXISTE'
    When method GET
    Then status 404
    And match response.error == 'Not Found'

  # ─── MOVIMIENTOS ──────────────────────────────────────────────────────────

  Scenario: Deposit increases saldoDisponible
    Given path '/cuentas'
    And request { numeroCuenta: 'IT-DEP-001', tipoCuenta: 'Ahorros', saldoInicial: 1000.00, estado: true, clienteId: 'ana-it' }
    When method POST
    Then status 201

    Given path '/movimientos'
    And request { tipoMovimiento: 'Depósito', valor: 500.00, numeroCuenta: 'IT-DEP-001' }
    When method POST
    Then status 201
    And match response.saldo == 1500.00

    Given path '/cuentas/IT-DEP-001'
    When method GET
    Then status 200
    And match response.saldoDisponible == 1500.00

  Scenario: Withdrawal decreases saldoDisponible
    Given path '/cuentas'
    And request { numeroCuenta: 'IT-RET-001', tipoCuenta: 'Ahorros', saldoInicial: 2000.00, estado: true, clienteId: 'jose-lema-it' }
    When method POST
    Then status 201

    Given path '/movimientos'
    And request { tipoMovimiento: 'Retiro', valor: -575.00, numeroCuenta: 'IT-RET-001' }
    When method POST
    Then status 201
    And match response.saldo == 1425.00

    Given path '/cuentas/IT-RET-001'
    When method GET
    Then status 200
    And match response.saldoDisponible == 1425.00

  Scenario: Withdrawal with exact balance results in zero
    Given path '/cuentas'
    And request { numeroCuenta: 'IT-ZERO-001', tipoCuenta: 'Ahorros', saldoInicial: 100.00, estado: true, clienteId: 'jose-lema-it' }
    When method POST
    Then status 201

    Given path '/movimientos'
    And request { tipoMovimiento: 'Retiro', valor: -100.00, numeroCuenta: 'IT-ZERO-001' }
    When method POST
    Then status 201
    And match response.saldo == 0.00

  Scenario: Insufficient balance returns 422 with required message
    Given path '/cuentas'
    And request { numeroCuenta: 'IT-INSUF-001', tipoCuenta: 'Corriente', saldoInicial: 100.00, estado: true, clienteId: 'marianela-it' }
    When method POST
    Then status 201

    Given path '/movimientos'
    And request { tipoMovimiento: 'Retiro', valor: -9999.00, numeroCuenta: 'IT-INSUF-001' }
    When method POST
    Then status 422
    And match response.message == 'Saldo no disponible'

  Scenario: Transaction on nonexistent account returns 404
    Given path '/movimientos'
    And request { tipoMovimiento: 'Depósito', valor: 100.00, numeroCuenta: 'NO-EXISTE' }
    When method POST
    Then status 404

  # ─── REPORTE ──────────────────────────────────────────────────────────────

  Scenario: Report returns array (may be empty if no transactions in range)
    Given path '/cuentas'
    And request { numeroCuenta: 'IT-REP-001', tipoCuenta: 'Ahorros', saldoInicial: 500.00, estado: true, clienteId: 'rep-cliente-it' }
    When method POST
    Then status 201

    Given path '/movimientos'
    And request { tipoMovimiento: 'Depósito', valor: 200.00, numeroCuenta: 'IT-REP-001' }
    When method POST
    Then status 201

    Given path '/reportes'
    And param clienteId = 'rep-cliente-it'
    And param fechaInicio = '2020-01-01'
    And param fechaFin = '2099-12-31'
    When method GET
    Then status 200
    And match response == '#array'
    And match response[0].NumeroCuenta == 'IT-REP-001'

  Scenario: Report missing required parameter returns 400
    Given path '/reportes'
    And param fechaInicio = '2022-01-01'
    And param fechaFin = '2022-12-31'
    When method GET
    Then status 400
    And match response.message contains 'clienteId'

  Scenario: Report for unknown clienteId returns empty array
    Given path '/reportes'
    And param clienteId = 'cliente-inexistente'
    And param fechaInicio = '2022-01-01'
    And param fechaFin = '2022-12-31'
    When method GET
    Then status 200
    And match response == '#[] _ == _'
