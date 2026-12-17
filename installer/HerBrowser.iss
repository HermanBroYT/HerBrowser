#define MyAppName "HerBrowser"
#define MyAppVersion "1.8.5"
[Setup]
AppId={{B1A2C3D4-E5F6-4789-ABCD-123456789085}
AppName={#MyAppName}
AppVersion={#MyAppVersion}
DefaultDirName={autopf}\HerBrowser
DefaultGroupName=HerBrowser
OutputDir=Output
OutputBaseFilename=HerBrowser-1.8.5-Setup
ArchitecturesInstallIn64BitMode=x64
Compression=lzma2
SolidCompression=yes
WizardStyle=modern
[Files]
Source: "..\publish\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs createallsubdirs
[Icons]
Name: "{group}\HerBrowser"; Filename: "{app}\HerBrowser.exe"
Name: "{autodesktop}\HerBrowser"; Filename: "{app}\HerBrowser.exe"; Tasks: desktopicon
[Tasks]
Name: "desktopicon"; Description: "Создать ярлык на рабочем столе"; GroupDescription: "Дополнительные значки:"
[Run]
Filename: "{app}\HerBrowser.exe"; Description: "Запустить HerBrowser"; Flags: nowait postinstall skipifsilent
