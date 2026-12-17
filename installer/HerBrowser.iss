#define MyAppName "HerBrowser"
#define MyAppVersion "1.8.5"
#define MyAppPublisher "HerBrowser"
#define MyAppExeName "HerBrowser-1.8.5.exe"
[Setup]
AppId={{D38B7C7A-0C4C-4D7B-A0AA-185000000185}
AppName={#MyAppName}
AppVersion={#MyAppVersion}
AppPublisher={#MyAppPublisher}
DefaultDirName={autopf}\HerBrowser
DefaultGroupName=HerBrowser
OutputDir=output
OutputBaseFilename=HerBrowser-1.8.5-Setup
Compression=lzma
SolidCompression=yes
WizardStyle=modern
ArchitecturesInstallIn64BitMode=x64
[Files]
Source: "..\publish\*"; DestDir: "{app}"; Flags: recursesubdirs ignoreversion
[Icons]
Name: "{autoprograms}\HerBrowser"; Filename: "{app}\HerBrowser-1.8.5.exe"
Name: "{autodesktop}\HerBrowser"; Filename: "{app}\HerBrowser-1.8.5.exe"
[Run]
Filename: "{app}\HerBrowser-1.8.5.exe"; Description: "Запустить HerBrowser"; Flags: postinstall nowait skipifsilent
