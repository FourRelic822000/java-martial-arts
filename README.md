# java-martial-arts

Self Defence Academy management system (SDAMS). One login opens each module.

## Run (JDK 11 or later, from the repository root)

macOS / Linux / Git Bash:

    find . -name "*.java" -exec javac -encoding UTF-8 -d out {} +
    java -cp out sdams.admin.Main

Windows PowerShell:

    javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java | ForEach-Object FullName)
    java -cp out sdams.admin.Main

## Demo logins

| Role | Username | Password |
|---|---|---|
| Administrator | admin | admin123 |
| Attendance Officer | attendance | attend123 |
| Facilities Officer | facility | facility123 |

## Data

All modules read and write text files in `data/`.
`data/students.txt` is shared: `studentId|name|phone|email|discipline`.
