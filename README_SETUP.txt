# EquipTrack - MySQL-connected starter

## Database setup
1. Open MySQL Workbench and connect to your local MySQL Server.
2. Open `equiptrack_schema.sql` and execute the whole script.
3. Check that `equiptrack_db` appears in the Schemas panel.

Demo login:
- Custodian: `custodian` / `Admin123!`
- Student: `student01` / `Student123!`

## Configure Java
1. Open `src/equiptrack/Database.java`.
2. Replace `YOUR_MYSQL_PASSWORD` with your MySQL root password.
3. In NetBeans: right-click project > Properties > Libraries > Add JAR/Folder.
4. Add the MySQL Connector/J JAR file.
5. Run `equiptrack.LoginFrame` using JDK 17.

## Implemented in this milestone
- Database-backed login with roles read from MySQL (role is not user-selectable).
- Database-backed inventory list and Add Equipment.
- Database-backed borrow request, approval, rejection, and return.
- Stock changes are persisted; damaged returns increase maintenance quantity and create a maintenance record.
- SQL schema already includes Reservations and Maintenance tables for the next milestone.

## Still to implement
Reservation scheduling/conflict checks, full maintenance workflow and repair completion, borrower limits, inventory edit/delete/search, user-specific borrowing history, and dashboard alerts. These are the next stages, not claimed as finished in this starter.
