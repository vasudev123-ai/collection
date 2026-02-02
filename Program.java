Program
import java.util.ArrayList; //same
import java.util.Random; //for generating random tickets
public class TrainBookingSwing { //CLASS DECLARATION
//DATABASE CONNECTION DETAILS
static final String DB_URL = "jdbc:mysql://localhost:3306/train_db";
static final String USER = "root";
static final String PASS = "Vasu@2006";
// BOOKING SYSTEM INNER CLASS HANDLES SQL OPERATION
static class BookingSystem {
Connection conn;
//constructor
public BookingSystem() {
try {
conn = DriverManager.getConnection(DB_URL, USER, PASS);
} catch (SQLException e) {
e.printStackTrace();
}
}
public List<String> searchTrains(String src, String dest) {
List<String> results = new ArrayList<>();
try { //use query for search trains given source and destination
String query = "SELECT * FROM trains WHERE source=? AND
destination=?";
PreparedStatement ps = conn.prepareStatement(query);
ps.setString(1, src);
ps.setString(2, dest);
ResultSet rs = ps.executeQuery();
while (rs.next()) {
results.add("Train " + rs.getInt("train_no") +
": " + rs.getString("name") +
" | Seats: " + rs.getInt("available_seats"));
}
rs.close();
} catch (SQLException e) {
e.printStackTrace();
}
return results;
}
//for booking

public String bookTicket(String pname, int age, String contact, int trainNo) {
try {
conn.setAutoCommit(false);
// Check seat availability
String checkSeats = "SELECT available_seats, total_seats FROM trains WHERE
train_no=?";
PreparedStatement ps1 = conn.prepareStatement(checkSeats);
ps1.setInt(1, trainNo);
ResultSet rs = ps1.executeQuery();
if (rs.next()) {
int available = rs.getInt("available_seats");
int total = rs.getInt("total_seats");
if (available <= 0) {
return "Booking Failed. Train is full.";
}
int seatNo = total - available + 1;
// Insert passenger
String insertPassenger = "INSERT INTO passengers(name, age, contact)
VALUES(?, ?, ?)";
PreparedStatement ps2 = conn.prepareStatement(insertPassenger,
Statement.RETURN_GENERATED_KEYS);
ps2.setString(1, pname);
ps2.setInt(2, age);
ps2.setString(3, contact);
ps2.executeUpdate();
ResultSet pKeys = ps2.getGeneratedKeys();
int passengerId = -1;
if (pKeys.next()) {
passengerId = pKeys.getInt(1);
}
// Create ticket
String ticketId = "T" + (1000 + new Random().nextInt(9000));
String insertTicket = "INSERT INTO tickets(ticket_id, train_no, passenger_id,
seat_no, status) VALUES(?, ?, ?, ?, ?)";
PreparedStatement ps3 = conn.prepareStatement(insertTicket);
ps3.setString(1, ticketId);
ps3.setInt(2, trainNo);
ps3.setInt(3, passengerId);
ps3.setInt(4, seatNo);
ps3.setString(5, "Confirmed");
ps3.executeUpdate();
// Update seat count
String updateSeats = "UPDATE trains SET available_seats=available_seats-1
WHERE train_no=?";
PreparedStatement ps4 = conn.prepareStatement(updateSeats);
ps4.setInt(1, trainNo);

ps4.executeUpdate();
conn.commit();
} else {
return "Booking Successful!\nTicket ID: " + ticketId + "\nSeat No: " + seatNo;
return "Invalid Train Number.";
}
} catch (SQLException e) {
try {
conn.rollback();
} catch (SQLException ex) {
ex.printStackTrace();
}
return "Booking Failed: " + e.getMessage();
}
}
//for cancel tickets
public String cancelTicket(String ticketId) {
try {
conn.setAutoCommit(false);
String query = "SELECT train_no, status FROM tickets WHERE ticket_id=?";
PreparedStatement ps = conn.prepareStatement(query);
ps.setString(1, ticketId);
ResultSet rs = ps.executeQuery();
if (rs.next()) {
String status = rs.getString("status");
int trainNo = rs.getInt("train_no");
if (!"Confirmed".equals(status)) {
return "Ticket already cancelled.";
}
// Cancel ticket
String cancel = "UPDATE tickets SET status='Cancelled' WHERE
ticket_id=?";
PreparedStatement ps2 = conn.prepareStatement(cancel);
ps2.setString(1, ticketId);
ps2.executeUpdate();
// Update seat
String updateTrain = "UPDATE trains SET available_seats=available_seats+1
WHERE train_no=?";
PreparedStatement ps3 = conn.prepareStatement(updateTrain);
ps3.setInt(1, trainNo);
ps3.executeUpdate();
conn.commit();
return "Ticket " + ticketId + " cancelled successfully.";
} else {
return "Ticket not found.";

}
} catch (SQLException e) {
try {
conn.rollback();
} catch (SQLException ex) {
ex.printStackTrace();
}
return "Cancellation Failed: " + e.getMessage();
")" +
+
")" +
}
}
//for get tickets
// shows ticket id,train details,passenger details,seat number and status
public String getTicketDetails(String ticketId) {
try {
String query = """
SELECT t.ticket_id, t.seat_no, t.status,
tr.name AS train_name, tr.train_no, tr.source, tr.destination,
p.name AS pname, p.age, p.contact
FROM tickets t
JOIN trains tr ON t.train_no = tr.train_no
JOIN passengers p ON t.passenger_id = p.id
WHERE t.ticket_id=?
""";
PreparedStatement ps = conn.prepareStatement(query);
ps.setString(1, ticketId);
ResultSet rs = ps.executeQuery();
if (rs.next()) {
return "Ticket ID: " + rs.getString("ticket_id") +
"\nTrain: " + rs.getString("train_name") + " (" + rs.getInt("train_no") +
"\nFrom: " + rs.getString("source") + " To: " + rs.getString("destination")
"\nPassenger: " + rs.getString("pname") + " (Age: " + rs.getInt("age") +
"\nContact: " + rs.getString("contact") +
"\nSeat No: " + rs.getInt("seat_no") +
"\nStatus: " + rs.getString("status");
} else {
return "Ticket not found.";
}
} catch (SQLException e) {
return "Error fetching ticket: " + e.getMessage();
}
}
}
// ====== GUI ======(MAIN METHOD)
public static void main(String[] args) {
SwingUtilities.invokeLater(() -> {

BookingSystem system = new BookingSystem();
//CREATE FRAMES
JFrame frame = new JFrame("Train Booking System (SQL)");
frame.setSize(600, 500);
frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
frame.setLayout(new BorderLayout());
//OUTPUT AREA
JTextArea output = new JTextArea();
output.setEditable(false);
JScrollPane scroll = new JScrollPane(output);
frame.add(scroll, BorderLayout.CENTER);
//BUTTON PANEL
JPanel panel = new JPanel();
panel.setLayout(new GridLayout(2, 4, 5, 5));
JButton searchBtn = new JButton("Search Train");
JButton bookBtn = new JButton("Book Ticket");
JButton cancelBtn = new JButton("Cancel Ticket");
JButton showBtn = new JButton("Show Ticket");
panel.add(searchBtn);
panel.add(bookBtn);
panel.add(cancelBtn);
panel.add(showBtn);
frame.add(panel, BorderLayout.NORTH);
//EVENT HANDLING
// Actions
searchBtn.addActionListener(e -> {
String src = JOptionPane.showInputDialog("Enter Source:");
String dest = JOptionPane.showInputDialog("Enter Destination:");
List<String> found = system.searchTrains(src, dest);
if (found.isEmpty()) {
output.setText("No trains found.");
} else {
output.setText("Available Trains:\n" + String.join("\n", found));
}
Number:"));
});
bookBtn.addActionListener(e -> {
try {
int trainNo = Integer.parseInt(JOptionPane.showInputDialog("Enter Train
String name = JOptionPane.showInputDialog("Passenger Name:");
int age = Integer.parseInt(JOptionPane.showInputDialog("Age:"));
String contact = JOptionPane.showInputDialog("Contact:");
String result = system.bookTicket(name, age, contact, trainNo);
output.setText(result);
} catch (Exception ex) {
output.setText("Invalid input!");
}
});

cancelBtn.addActionListener(e -> {
String tid = JOptionPane.showInputDialog("Enter Ticket ID:");
String result = system.cancelTicket(tid);
output.setText(result);
});
showBtn.addActionListener(e -> {
String tid = JOptionPane.showInputDialog("Enter Ticket ID:");
String result = system.getTicketDetails(tid);
output.setText(result);
});
frame.setVisible(true);
});
}
}