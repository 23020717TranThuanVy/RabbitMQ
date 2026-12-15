param(
    [Parameter(Mandatory = $true, Position = 0)]
    [ValidateSet("RegistrationProgram", "EmailProgram", "FeeProgram", "TimetableProgram", "StatisticsProgram")]
    [string]$Program
)

# Set both the native terminal code page and PowerShell's .NET encodings.
& "$env:WINDIR\System32\chcp.com" 65001 | Out-Null
$utf8 = [System.Text.UTF8Encoding]::new($false)
[Console]::InputEncoding = $utf8
[Console]::OutputEncoding = $utf8
$OutputEncoding = $utf8

& mvn exec:java "-Dexec.mainClass=vn.edu.demo.$Program"
