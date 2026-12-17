CampusDesk - how to run in VS Code
1. Install JDK 17 (or newer), Apache Maven, and the "Extension Pack for Java" in VS Code.
2. Unzip, then File > Open Folder > CampusDesk (the folder containing pom.xml).
3. Terminal > New Terminal, then:   mvn compile exec:java
   (The first run needs internet to download the SQLite driver.)
Without the mvn command: open the folder, wait for the Java import to finish,
open src/main/java/campusdesk/Main.java and click "Run".

campusdesk.db is created automatically in the folder you run from.
Use: add courses first, then students, then attendance and marks.

COLLEGE MANAGEMENT UPGRADE
Default login: admin / admin123 (created on first launch; change it under Users > Save).
Create Faculty logins under Users. Back up campusdesk.db before the first upgraded run.
Run from the same folder as before so the existing campusdesk.db is used.
