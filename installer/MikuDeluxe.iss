; Script de Inno Setup para Miku Deluxe Official Store
; Se compila con build-installer.bat (o abriendo este archivo en Inno Setup Compiler).

#define AppName "Miku Deluxe Official Store"
#define AppVersion "1.0.0"
#define AppExe "MikuDeluxe.exe"

[Setup]
AppId={{5A18CC2A-A6BE-4382-8736-C3EBBEB3094B}
AppName={#AppName}
AppVersion={#AppVersion}
AppPublisher=IGN-R
AppPublisherURL=https://github.com/IGN-R/TiendaMiku-OOP
DefaultDirName={autopf}\MikuDeluxe
DefaultGroupName=Miku Deluxe
DisableProgramGroupPage=yes
OutputDir=..\target\setup
OutputBaseFilename=MikuDeluxe-Setup-{#AppVersion}
SetupIconFile=Installer.ico
UninstallDisplayIcon={app}\{#AppExe}
Compression=lzma2
SolidCompression=yes
WizardStyle=modern
ArchitecturesInstallIn64BitMode=x64compatible

[Languages]
Name: "spanish"; MessagesFile: "compiler:Languages\Spanish.isl"

[Tasks]
Name: "escritorio"; Description: "Crear un acceso directo en el escritorio"; GroupDescription: "Accesos directos:"

[Files]
Source: "..\target\installer-out\MikuDeluxe\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs createallsubdirs

[Icons]
Name: "{group}\Miku Deluxe"; Filename: "{app}\{#AppExe}"
Name: "{group}\Desinstalar Miku Deluxe"; Filename: "{uninstallexe}"
Name: "{autodesktop}\Miku Deluxe"; Filename: "{app}\{#AppExe}"; Tasks: escritorio

[Run]
Filename: "{app}\{#AppExe}"; Description: "Abrir Miku Deluxe"; Flags: nowait postinstall skipifsilent
