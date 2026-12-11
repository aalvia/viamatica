$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8080/api'
$proxy = 'http://localhost:4200/api'
$fails = [System.Collections.Generic.List[string]]::new()
$ok = 0

function Fail([string]$name, [string]$detail) {
    $script:fails.Add("$name :: $detail")
    Write-Host "FAIL  $name - $detail" -ForegroundColor Red
}

function Pass([string]$name) {
    $script:ok++
    Write-Host "OK    $name" -ForegroundColor Green
}

function Invoke-Api {
    param(
        [string]$Method,
        [string]$Url,
        [string]$Token,
        [object]$Body,
        [switch]$AllowError
    )
    $headers = @{ Accept = 'application/json' }
    if ($Token) { $headers.Authorization = "Bearer $Token" }
    $params = @{
        Method      = $Method
        Uri         = $Url
        Headers     = $headers
        ContentType = 'application/json'
    }
    if ($null -ne $Body) {
        $params.Body = ($Body | ConvertTo-Json -Depth 8 -Compress)
    }
    try {
        if ($AllowError -and $PSVersionTable.PSVersion.Major -ge 7) {
            $params.SkipHttpErrorCheck = $true
        }
        return Invoke-RestMethod @params
    } catch {
        if (-not $AllowError) { throw }
        $resp = $_.Exception.Response
        if (-not $resp) { return @{ code = 'ERR'; message = $_.Exception.Message } }
        $stream = $resp.GetResponseStream()
        if (-not $stream) { return @{ code = 'ERR'; message = $_.Exception.Message } }
        $raw = [System.IO.StreamReader]::new($stream).ReadToEnd()
        try { return $raw | ConvertFrom-Json } catch { return @{ code = 'ERR'; message = $raw } }
    }
}

function Login([string]$user, [string]$pass) {
    $r = Invoke-Api POST "$base/auth/login" -Body @{ username = $user; password = $pass }
    if (-not $r.data.token) { throw "Login $user sin token: $($r | ConvertTo-Json -Compress)" }
    return $r.data
}

$stamp = Get-Date -Format 'HHmmss'
Write-Host "`n=== Flujo PDF ===`n"

# 0. Infra
try {
    $front = Invoke-WebRequest -Uri 'http://localhost:4200' -UseBasicParsing
    if ($front.StatusCode -eq 200) { Pass 'Frontend 4200' } else { Fail 'Frontend 4200' $front.StatusCode }
} catch { Fail 'Frontend 4200' $_.Exception.Message }

try {
    $docs = Invoke-WebRequest -Uri "$base/v3/api-docs" -UseBasicParsing
    if ($docs.StatusCode -eq 200) { Pass 'Swagger / api-docs' } else { Fail 'Swagger' $docs.StatusCode }
} catch { Fail 'Swagger' $_.Exception.Message }

# 1. Login roles
try {
    $admin = Login 'admin123' 'Admin1234'
    if ($admin.role -eq 'ADMINISTRADOR') { Pass 'Login administrador' } else { Fail 'Login administrador' $admin.role }
} catch { Fail 'Login administrador' $_.Exception.Message; throw }

try {
    $gestor = Login 'gestor123' 'Gestor1234'
    if ($gestor.role -eq 'GESTOR') { Pass 'Login gestor' } else { Fail 'Login gestor' $gestor.role }
} catch { Fail 'Login gestor' $_.Exception.Message }

try {
    $cajero = Login 'cajero123' 'Cajero1234'
    $cajero2 = Login 'cajero234' 'Cajero2345'
    if ($cajero.role -eq 'CAJERO') { Pass 'Login cajero' } else { Fail 'Login cajero' $cajero.role }
    Invoke-Api DELETE "$base/cashes/1/session" $cajero.token -AllowError | Out-Null
    Invoke-Api DELETE "$base/cashes/1/session" $cajero2.token -AllowError | Out-Null
} catch { Fail 'Login cajero' $_.Exception.Message }

try {
    $clienteSeed = Login 'cliente123' 'Cliente1234'
    if ($clienteSeed.role -eq 'CLIENTE') { Pass 'Login cliente semilla' } else { Fail 'Login cliente semilla' $clienteSeed.role }
} catch { Fail 'Login cliente semilla' $_.Exception.Message }

# 2. Validaciones de login
try {
    $bad = Invoke-Api POST "$base/auth/login" -AllowError -Body @{ username = 'admin123'; password = 'Mala1234' }
    if ($bad.code -eq 'AUT_001') { Pass 'Login invalido AUT_001' } else { Fail 'Login invalido' $bad.code }
} catch { Fail 'Login inválido' $_.Exception.Message }

# 3. Recuperar contraseña
try {
    $rec = Invoke-Api POST "$base/auth/password-recovery" -Body @{ username = 'cliente123' }
    if ($rec.data.resetToken) { Pass 'Recuperar contraseña' } else { Fail 'Recuperar contraseña' ($rec | ConvertTo-Json -Compress) }
} catch { Fail 'Recuperar contraseña' $_.Exception.Message }

# 4. Menú por rol
try {
    $mAdmin = Invoke-Api GET "$base/auth/menu" $admin.token
    $mGestor = Invoke-Api GET "$base/auth/menu" $gestor.token
    $mCajero = Invoke-Api GET "$base/auth/menu" $cajero.token
    $mCliente = Invoke-Api GET "$base/auth/menu" $clienteSeed.token
    $adminRoutes = @($mAdmin.data | ForEach-Object { $_.route })
    $gestorRoutes = @($mGestor.data | ForEach-Object { $_.route })
    $cajeroRoutes = @($mCajero.data | ForEach-Object { $_.route })
    $clienteRoutes = @($mCliente.data | ForEach-Object { $_.route })
    if ($adminRoutes -contains '/dashboard' -and $adminRoutes -contains '/admin/usuarios') { Pass 'Menú admin' } else { Fail 'Menú admin' ($adminRoutes -join ',') }
    if ($gestorRoutes -contains '/gestor/turnos' -and $gestorRoutes -notcontains '/dashboard') { Pass 'Menú gestor' } else { Fail 'Menú gestor' ($gestorRoutes -join ',') }
    if ($cajeroRoutes -contains '/cajero/caja' -and $cajeroRoutes -contains '/cajero/clientes') { Pass 'Menú cajero' } else { Fail 'Menú cajero' ($cajeroRoutes -join ',') }
    if ($clienteRoutes -contains '/home' -and $clienteRoutes.Count -eq 1) { Pass 'Menú cliente' } else { Fail 'Menú cliente' ($clienteRoutes -join ',') }
} catch { Fail 'Menú por rol' $_.Exception.Message }

# 5. Admin: indicadores y CRUD usuario
try {
    $dash = Invoke-Api GET "$base/dashboard" $admin.token
    if ($null -ne $dash.data.blockedUsers) { Pass 'Dashboard admin' } else { Fail 'Dashboard admin' ($dash | ConvertTo-Json -Compress) }
} catch { Fail 'Dashboard admin' $_.Exception.Message }

try {
    $newUser = Invoke-Api POST "$base/users" $admin.token @{
        username = "gestor$stamp"
        password = 'Gestor1234'
        email    = "gestor$stamp@viamatica.test"
        role     = 'GESTOR'
    }
    if ($newUser.code -eq 'SUC_001' -and $newUser.data.status -eq 'ACT') { Pass 'Admin crea gestor ACT' } else { Fail 'Admin crea gestor' ($newUser | ConvertTo-Json -Compress) }
    $dup = Invoke-Api POST "$base/users" $admin.token -AllowError @{
        username = "gestor$stamp"
        password = 'Gestor1234'
        email    = "otro$stamp@viamatica.test"
        role     = 'GESTOR'
    }
    if ($dup.code -eq 'NEG_001') { Pass 'Usuario duplicado NEG_001' } else { Fail 'Usuario duplicado' $dup.code }
    $badUser = Invoke-Api POST "$base/users" $admin.token -AllowError @{
        username = 'andy'
        password = 'Gestor1234'
        email    = "bad$stamp@viamatica.test"
        role     = 'GESTOR'
    }
    if ($badUser.code -in @('VAL_001', 'VAL_002')) { Pass 'Usuario corto VAL_002' } else { Fail 'Usuario corto' $badUser.code }
} catch { Fail 'CRUD usuarios admin' $_.Exception.Message }

try {
    $pen = Invoke-Api POST "$base/users" $gestor.token @{
        username = "cajero$stamp"
        password = 'Cajero1234'
        email    = "cajero$stamp@viamatica.test"
        role     = 'CAJERO'
    }
    if ($pen.data.status -eq 'PEN') { Pass 'Gestor crea cajero PEN' } else { Fail 'Gestor crea PEN' $pen.data.status }
    $homeGestor = Invoke-Api GET "$base/dashboard/summary" $gestor.token
    $pendingNames = @($homeGestor.data.pendingUsers | ForEach-Object { $_.username })
    if ($pendingNames -contains "cajero$stamp") { Pass 'Bienvenida gestor pendientes' } else { Fail 'Bienvenida gestor pendientes' ($pendingNames -join ',') }
    $appr = Invoke-Api PATCH "$base/users/$($pen.data.id)/approve" $admin.token
    if ($appr.data.status -eq 'ACT') { Pass 'Admin aprueba usuario' } else { Fail 'Admin aprueba' $appr.data.status }
} catch { Fail 'Aprobación gestor/admin' $_.Exception.Message }

# 6. Catálogo formas de pago (bug anterior)
try {
    $methods = Invoke-Api GET "$base/payment-methods" $cajero.token
    $descs = @($methods.data | ForEach-Object { $_.description })
    if ($methods.data.Count -ge 4 -and ($descs -contains 'Efectivo')) { Pass 'Formas de pago con id y descripción' } else { Fail 'Formas de pago' ($methods | ConvertTo-Json -Compress) }
    $viaFront = Invoke-Api GET "$proxy/payment-methods" $cajero.token
    if ($viaFront.data.Count -ge 4) { Pass 'Formas de pago vía frontend /api' } else { Fail 'Formas de pago proxy' ($viaFront | ConvertTo-Json -Compress) }
} catch { Fail 'Formas de pago' $_.Exception.Message }

# 7. Registro independiente de cliente + turno AC
$id = '17' + (Get-Random -Minimum 10000000 -Maximum 99999999)
$phone = '09' + (Get-Random -Minimum 10000000 -Maximum 99999999)
$regUser = "cliente$stamp"
try {
    $reg = Invoke-Api POST "$base/auth/register" -Body @{
        username         = $regUser
        password         = 'Cliente1234'
        name             = 'Lucia'
        lastName         = 'Paredes'
        identification   = $id
        email            = "$regUser@viamatica.test"
        phoneNumber      = $phone
        address          = 'Avenida Amazonas N34-451 y Naciones Unidas'
        referenceAddress = 'Edificio Viamatica, planta baja, frente al parque'
    }
    if ($reg.code -eq 'SUC_001' -and $reg.data.clientId) { Pass 'Registro cliente independiente' } else { Fail 'Registro cliente' ($reg | ConvertTo-Json -Compress) }
    $turnReq = Invoke-Api POST "$base/auth/register/turn" -Body @{ username = $regUser; password = 'Cliente1234' }
    $turnCode = $turnReq.data.turn.description
    if ($turnCode -match '^AC\d{4}$') { Pass "Turno de contratación $turnCode" } else { Fail 'Turno AC' $turnCode }
    $cli = Login $regUser 'Cliente1234'
    $sum = Invoke-Api GET "$base/dashboard/summary" $cli.token
    $sol = @($sum.data.requested | ForEach-Object { $_.description })
    if ($sol -contains $turnCode) { Pass 'Cliente ve turno solicitado' } else { Fail 'Cliente ve solicitado' ($sol -join ',') }
    if ($sum.data.user.username -eq $regUser) { Pass 'Bienvenida datos del usuario' } else { Fail 'Bienvenida usuario' $sum.data.user.username }
} catch { Fail 'Registro independiente' $_.Exception.Message }

# 8. Gestor asigna turno a caja
try {
    $turns = Invoke-Api GET "$base/turns" $gestor.token
    $ac = $turns.data | Where-Object { $_.description -eq $turnCode } | Select-Object -First 1
    if (-not $ac) { Fail 'Gestor ve turno AC' 'no está en el listado' }
    else {
        $asg = Invoke-Api PATCH "$base/turns/$($ac.id)/assign" $gestor.token @{ cashId = 1 }
        if ($asg.data.cashId -eq 1) { Pass 'Gestor asigna turno a Caja Matriz' } else { Fail 'Asignar turno' ($asg | ConvertTo-Json -Compress) }
    }
} catch { Fail 'Gestor asigna turno' $_.Exception.Message }

# 9. Caja: máximo 2 y exclusión mutua
try {
    $mine = Invoke-Api GET "$base/cashes/mine" $cajero.token
    $ids = @($mine.data | ForEach-Object { $_.cashId })
    if ($ids -contains 1) { Pass 'Cajero asignado a caja 1' } else { Fail 'Cajero mine' ($ids -join ',') }
    $open1 = Invoke-Api POST "$base/cashes/1/session" $cajero.token
    if ($open1.data.sessionActive -eq $true) { Pass 'Cajero abre sesión caja 1' } else { Fail 'Abrir sesión' ($open1 | ConvertTo-Json -Compress) }
    $open2 = Invoke-Api POST "$base/cashes/1/session" $cajero2.token -AllowError
    if ($open2.code -eq 'NEG_004') { Pass 'Exclusión mutua NEG_004' } else { Fail 'Exclusión mutua' $open2.code }
    $norte = Invoke-Api POST "$base/cashes/2/session" $cajero.token -AllowError
    if ($norte.code -in @('NEG_009', 'ERR_001') -or $norte.message -match 'Asignación') { Pass 'Caja 2 no asignada se rechaza' } else { Fail 'Caja 2 no asignada' "$($norte.code) $($norte.message)" }
} catch { Fail 'Sesión de caja' $_.Exception.Message }

# 10. Buscar por identificación y atender
try {
    $found = Invoke-Api GET "$base/clients/identification/$id" $cajero.token
    if ($found.data.identification -eq $id -and $found.data.name -eq 'Lucia') { Pass 'Buscar cliente por identificación' } else { Fail 'Buscar cliente' ($found | ConvertTo-Json -Compress) }
    $ownTurns = Invoke-Api GET "$base/turns/client/$($found.data.id)" $cajero.token
    $pending = $ownTurns.data | Where-Object { $_.description -eq $turnCode } | Select-Object -First 1
    if ($pending.status -eq 'SOL') { Pass 'Cajero ve turno SOL del cliente' } else { Fail 'Turno del cliente' ($ownTurns | ConvertTo-Json -Compress) }
    $taken = Invoke-Api POST "$base/turns/$($pending.id)/take" $cajero.token
    if ($taken.data.status -eq 'CUR') { Pass 'Cajero atiende turno (SOL → CUR)' } else { Fail 'Atender turno' ($taken | ConvertTo-Json -Compress) }
} catch { Fail 'Atención de turno' $_.Exception.Message }

# 11. Contratar, pagar, cambiar servicio, cambiar pago, cancelar
try {
    $contract = Invoke-Api POST "$base/contracts" $cajero.token @{
        clientId        = $found.data.id
        serviceId       = 1
        paymentMethodId = 1
        startAt         = [DateTime]::UtcNow.ToString('o')
        endAt           = [DateTime]::UtcNow.AddYears(1).ToString('o')
    }
    if ($contract.data.status -eq 'VIG') { Pass 'Contratar servicio VIG' } else { Fail 'Contratar' ($contract | ConvertTo-Json -Compress) }
    $endOriginal = $contract.data.endAt
    $pay = Invoke-Api POST "$base/payments" $cajero.token @{
        clientId   = $found.data.id
        contractId = $contract.data.id
        amount     = 22.50
    }
    if ($pay.data.id) { Pass 'Registrar pago' } else { Fail 'Pago' ($pay | ConvertTo-Json -Compress) }
    $chg = Invoke-Api POST "$base/contracts/$($contract.data.id)/service" $cajero.token @{ newServiceId = 3 }
    $sameEnd = ([string]$chg.data.endAt).Substring(0, 16) -eq ([string]$endOriginal).Substring(0, 16)
    if ($chg.data.status -eq 'REN' -and $sameEnd) { Pass 'Cambio servicio VIG→SUS / REN misma fecha fin' } else { Fail 'Cambio servicio' "status=$($chg.data.status) end=$($chg.data.endAt) expected=$endOriginal" }
    $pay2 = Invoke-Api POST "$base/contracts/$($chg.data.id)/payment-method" $cajero.token @{ paymentMethodId = 2 }
    if ($pay2.data.paymentMethodId -eq 2) { Pass 'Cambio de forma de pago' } else { Fail 'Cambio pago' ($pay2 | ConvertTo-Json -Compress) }
    $can = Invoke-Api POST "$base/contracts/$($chg.data.id)/cancel" $cajero.token
    if ($can.data.status -eq 'CAN' -and $can.data.endAt) { Pass 'Cancelación actualiza estado y fecha fin' } else { Fail 'Cancelar' ($can | ConvertTo-Json -Compress) }
} catch { Fail 'Procesos de caja' $_.Exception.Message }

# 12. Cajero registra cliente (sin auto-registro)
try {
    $id2 = '18' + (Get-Random -Minimum 10000000 -Maximum 99999999)
    $created = Invoke-Api POST "$base/clients" $cajero.token @{
        name             = 'Marco'
        lastName         = 'Salazar'
        identification   = $id2
        email            = "marco$stamp@viamatica.test"
        phoneNumber      = '0987654321'
        address          = 'Calle 10 de Agosto N24-120 y Cordero Quito'
        referenceAddress = 'A una cuadra del parque El Ejido, local 3'
    }
    if ($created.data.identification -eq $id2) { Pass 'Cajero registra cliente' } else { Fail 'Cajero registra cliente' ($created | ConvertTo-Json -Compress) }
    $badId = Invoke-Api POST "$base/clients" $cajero.token -AllowError @{
        name             = 'Marco'
        lastName         = 'Salazar'
        identification   = '123'
        email            = "x$stamp@viamatica.test"
        phoneNumber      = '0987654321'
        address          = 'Calle 10 de Agosto N24-120 y Cordero Quito'
        referenceAddress = 'A una cuadra del parque El Ejido, local 3'
    }
    if ($badId.code -in @('VAL_001', 'VAL_004')) { Pass 'Identificacion invalida' } else { Fail 'Identificacion invalida' $badId.code }
} catch { Fail 'CRUD clientes cajero' $_.Exception.Message }

# 13. Gestor genera turno PS y cajero lo atiende al cliente de caja
try {
    $ps = Invoke-Api POST "$base/turns" $gestor.token @{ attentionTypeId = 2 }
    if ($ps.data.description -match '^PS\d{4}$') { Pass "Generar turno $($ps.data.description)" } else { Fail 'Generar PS' $ps.data.description }
    $psAsg = Invoke-Api PATCH "$base/turns/$($ps.data.id)/assign" $gestor.token @{ cashId = 1 }
    $att = Invoke-Api POST "$base/turns/$($ps.data.id)/attention" $cajero.token @{ clientId = $created.data.id }
    if ($att.data.status -eq 'CUR') { Pass 'Cajero inicia atención de turno generado' } else { Fail 'Atención PS' ($att | ConvertTo-Json -Compress) }
    $fin = Invoke-Api PATCH "$base/turns/attentions/$($att.data.attentionId)/status/FIN" $cajero.token
    if ($fin.data.status -eq 'FIN') { Pass 'Finalizar atención' } else { Fail 'Finalizar' $fin.data.status }
    $finAc = Invoke-Api PATCH "$base/turns/attentions/$($taken.data.attentionId)/status/FIN" $cajero.token
    if ($finAc.data.status -eq 'FIN') { Pass 'Finalizar turno de contratación' } else { Fail 'Finalizar AC' $finAc.data.status }
} catch { Fail 'Turnos gestor/cajero' $_.Exception.Message }

# 14. Bienvenida cliente después del flujo
try {
    $sum2 = Invoke-Api GET "$base/dashboard/summary" $cli.token
    $finCodes = @($sum2.data.finished | ForEach-Object { $_.description })
    if ($finCodes -contains $turnCode) { Pass 'Cliente ve turno finalizado' } else { Fail 'Cliente finalizados' ($finCodes -join ',') }
} catch { Fail 'Resumen cliente final' $_.Exception.Message }

# 15. Cerrar sesión
try {
    $close = Invoke-Api DELETE "$base/cashes/1/session" $cajero.token
    if ($close.data.sessionActive -eq $false) { Pass 'Cerrar sesión de caja' } else { Fail 'Cerrar sesión' ($close | ConvertTo-Json -Compress) }
} catch { Fail 'Cerrar sesión' $_.Exception.Message }

Write-Host "`n=== Resultado: $ok OK, $($fails.Count) FAIL ===`n"
$fails | ForEach-Object { Write-Host $_ -ForegroundColor Red }
if ($fails.Count -gt 0) { exit 1 } else { exit 0 }
