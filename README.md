# Medilink Hospital Management System (HMS)

Medilink HMS is a comprehensive, role-based Spring Boot web application designed to streamline hospital operations, including patient registration, ward management, lab tests, equipment tracking, and billing.

## 🌟 Key Features
- **Role-Based Access Control**: Secure login and distinct dashboards for Admins, Doctors, Clerks, and Lab Personnel.
- **Patient Management**: Register patients, track admissions, and manage treatment histories.
- **Ward & Bed Management**: Track wards and real-time bed availability.
- **Equipment Tracking**: Manage critical hospital equipment and their assignments.
- **Lab Facilities**: Manage laboratory tests, costs, and availability.
- **Invoicing & Billing**: Automated invoice generation based on treatments and lab tests.

## 🛠️ Technology Stack
- **Backend**: Java 17, Spring Boot, Spring Data JPA
- **Frontend**: HTML5, CSS3 (Bootstrap 5), Thymeleaf Template Engine
- **Database**: H2 In-Memory Database (No external installation required)
- **Build Tool**: Maven

---

## 🔑 Default Login Credentials
Upon starting the application, the database is pre-seeded with the following Admin account:
- **Username**: `admin`
- **Password**: `admin123`

*(Other roles like Doctor, Clerk, and Lab Personnel can be created from the Admin Dashboard or the registration page).*

---

## 🚀 How to Run the Application

The application uses an embedded Tomcat server and an in-memory H2 database, making it extremely easy to run without any complex infrastructure setup.

### Option 1: Running in VS Code (Visual Studio Code)

**Prerequisites:**
- Install the **Extension Pack for Java** by Microsoft.
- Install the **Spring Boot Extension Pack** by VMware.

**Steps:**
1. Open the project folder (`management-system`) in VS Code.
2. Wait a few moments for the Java language server to initialize and recognize the Maven project structure.
3. In the Explorer pane on the left, expand `src/main/java/com/hospital/management_system`.
4. Open the file `ManagementSystemApplication.java`.
5. Click the **"Run"** or **"Debug"** text that appears directly above the `public static void main(String[] args)` method.
   *(Alternatively, you can open the "Spring Boot Dashboard" in the side activity bar and click the "Play" button next to `management-system`).*
6. The terminal will open and display the Spring Boot startup logs. Wait until you see `Started ManagementSystemApplication in X seconds`.
7. Open your web browser and navigate to: [http://localhost:8081](http://localhost:8081)

### Option 2: Running in Eclipse IDE

**Prerequisites:**
- Eclipse IDE for Enterprise Java and Web Developers (or standard Eclipse with Java extensions).
- Java 17+ installed on your system.

**Steps:**
1. Open Eclipse and navigate to **File** > **Import...**
2. Select **Maven** > **Existing Maven Projects** and click **Next**.
3. Click **Browse...** and select the `management-system` folder, then click **Finish**.
4. Wait for Eclipse to download the required Maven dependencies and build the workspace (watch the progress bar in the bottom right corner).
5. Once built, expand the project in the **Project Explorer** on the left.
6. Navigate to `src/main/java` > `com.hospital.management_system`.
7. Right-click on `ManagementSystemApplication.java`.
8. Select **Run As** > **Java Application** (or **Spring Boot App** if you have the Spring Tools plugin installed).
9. Check the Console tab at the bottom to see the startup logs.
10. Open your web browser and navigate to: [http://localhost:8081](http://localhost:8081)

### Option 3: Running via Command Line (Terminal)

If you have Maven installed on your system, you can run the application directly from the command line:

1. Open a terminal or command prompt.
2. Navigate to the root directory of the project (where the `pom.xml` file is located).
3. Run the following command:
   ```bash
   mvn spring-boot:run
   ```
4. Once the application starts, open your browser and go to [http://localhost:8081](http://localhost:8081).

---

## 🗄️ Database Access (H2 Console)
Because this project uses an in-memory database, the data is reset every time the application stops. You can inspect the live database while the application is running:

1. Navigate to: [http://localhost:8081/h2-console](http://localhost:8081/h2-console)
2. Use the following connection details:
   - **JDBC URL**: `jdbc:h2:mem:hospitaldb`
   - **Username**: `sa`
   - **Password**: *(leave blank)*
3. Click **Connect** to view your tables (`HOSPITAL_USERS`, `PATIENTS`, `WARDS`, `EQUIPMENT`, `LAB_FACILITIES`, etc.).
