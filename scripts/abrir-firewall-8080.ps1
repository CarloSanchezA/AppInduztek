# Abre el puerto 8080 en el Firewall de Windows para que el telefono fisico
# pueda llegar al backend Spring Boot.
#
# Uso: abrir PowerShell como Administrador y ejecutar
#      .\scripts\abrir-firewall-8080.ps1

$ErrorActionPreference = "Stop"

$esAdministrador = (
    New-Object Security.Principal.WindowsPrincipal(
        [Security.Principal.WindowsIdentity]::GetCurrent()
    )
).IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)

if (-not $esAdministrador) {
    Write-Host ""
    Write-Host "Este script necesita permisos de administrador." -ForegroundColor Red
    Write-Host "Abre PowerShell con 'Ejecutar como administrador' y vuelve a intentarlo:" -ForegroundColor Yellow
    Write-Host "  .\scripts\abrir-firewall-8080.ps1" -ForegroundColor Yellow
    Write-Host ""
    exit 1
}

$nombreRegla = "AppInduztek backend 8080"
$regla = Get-NetFirewallRule -DisplayName $nombreRegla -ErrorAction SilentlyContinue

if ($regla) {
    Write-Host "La regla '$nombreRegla' ya existe. No se hacen cambios." -ForegroundColor Green
} else {
    New-NetFirewallRule `
        -DisplayName $nombreRegla `
        -Description "Permite que la app AppInduztek (telefono en la red Wi-Fi) use el backend Spring Boot" `
        -Direction Inbound `
        -Protocol TCP `
        -LocalPort 8080 `
        -Action Allow `
        -Profile Private, Domain | Out-Null

    Write-Host "Regla creada: puerto TCP 8080 abierto para redes privadas." -ForegroundColor Green
}

# Muestra las IPv4 de la PC: esa es la IP que usa la app
# (o la que encuentra sola el boton "Detectar servidor").
Write-Host ""
Write-Host "Direcciones IPv4 de esta PC:" -ForegroundColor Cyan
Get-NetIPAddress -AddressFamily IPv4 |
    Where-Object { $_.IPAddress -notlike "127.*" -and $_.IPAddress -notlike "169.254.*" } |
    Select-Object IPAddress, InterfaceAlias |
    Format-Table -AutoSize

Write-Host "URL en el telefono:  http://<IPv4_de_la_PC>:8080/" -ForegroundColor Cyan
Write-Host "En el emulador:      http://10.0.2.2:8080/" -ForegroundColor Cyan
Write-Host ""
Write-Host "Comprobacion desde el navegador del telefono:" -ForegroundColor Cyan
Write-Host "  http://<IPv4_de_la_PC>:8080/api/usuarios   -> debe mostrar JSON" -ForegroundColor Cyan
