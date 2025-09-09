@echo off
echo Running Basic Smart Notepad Application (CSS-free)...
cd /d "E:\3rd_Year_1st _Semester\Java\Mini_Project\notepad"
mvn clean compile
mvn org.openjfx:javafx-maven-plugin:0.0.8:run -Djavafx.mainClass=com.rakib.BasicNotepadApp
pause
