Running the Spring Boot Backend Locally
1. Install Java JDK 25
- Download and install Eclipse Temurin JDK 25. (https://adoptium.net/temurin/releases)
- Select JDK 25 (not just a JRE).
- After installation, verify Java is installed by opening a terminal and running:
java -version

In PowerShell, select the JDK for the current terminal before running Maven. Replace the path if your JDK 25 installation is in a different location:
```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-25.0.5.8-hotspot"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
java -version
```

Confirm that the Maven wrapper also uses Java 25:
```powershell
.\mvnw.cmd -version
```


2. Open the Backend Directory
Open a terminal in the project's root directory and navigate to the backend folder:
cd backend


3. Run the Spring Boot Application
The project includes a Maven Wrapper, so you don't need to install Maven separately.

Windows:
.\mvnw.cmd clean spring-boot:run


Mac/Linux:
./mvnw spring-boot:run


The first launch may take a little longer because Maven needs to download the required dependencies.
4. Verify the Backend Is Running
Once Spring Boot starts successfully, you should see a message similar to:
Tomcat started on port 8080
Started BackendApplication


The backend is now running locally and accessible at:

http://localhost:8080

To stop the backend, press Ctrl + C in the terminal.