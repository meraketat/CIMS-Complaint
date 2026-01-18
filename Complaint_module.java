package CIMS_Complaints;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


class Customer {

    private String fullName;

    public Customer(String fullName) {
        this.fullName = fullName;
    }

    public String getFullName() {
        return fullName;
    }
}

class Employee {

    private String fullName;
    private String jobTitle;

    public Employee(String fullName, String jobTitle) {
        this.fullName = fullName;
        this.jobTitle = jobTitle;
    }

    public String getFullName() {
        return fullName;
    }

    @Override
    public String toString() {
        return fullName;
    }
}


class ComplaintType {

    private String name;

    public ComplaintType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}

class Complaint {

    private final int id;
    private final String title;
    private final String status;
    private final LocalDate date;
    private final Customer customer;
    private final Employee employee;
    private final ComplaintType type;

    public Complaint(int id, String title, String status,
            Customer customer, Employee employee, ComplaintType type) {
        this.id = id;
        this.title = title;
        this.status = status;
        this.customer = customer;
        this.employee = employee;
        this.type = type;
        this.date = LocalDate.now();
    }

    public int getId() {
        return id;
    }

    public Object[] toRow() {
        return new Object[]{
            id,
            title,
            status,
            date,
            type.getName(),
            customer.getFullName(),
            employee.getFullName()
        };
    }

    
    public static Complaint binarySearchById(List<Complaint> list, int targetId) {
        int left = 0;
        int right = list.size() - 1;

        while (left <= right) {
            int mid = (left + right) / 2;
            int midId = list.get(mid).getId();

            if (midId == targetId) {
                return list.get(mid);
            } else if (midId < targetId) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }
        return null;
    }
}


public class CIMS_Complaints extends JFrame {

    private final List<Complaint> complaints = new ArrayList<>();

    private JTextField tfId = new JTextField();
    private JTextField tfTitle = new JTextField();
    private JTextField tfCustomer = new JTextField();

    private final JComboBox<String> cbStatus
            = new JComboBox<>(new String[]{"Open", "Closed"});

    private JComboBox<Employee> cbEmployees = new JComboBox<>();
    private JComboBox<ComplaintType> cbTypes = new JComboBox<>();

    private DefaultTableModel tableModel;
    private JTable table;

    public CIMS_Complaints() {
        super("Customer Complaint System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);

     
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addField(form, gbc, row++, "Complaint ID:", tfId);
        addField(form, gbc, row++, "Title:", tfTitle);
        addField(form, gbc, row++, "Customer Name:", tfCustomer);
        addField(form, gbc, row++, "Status:", cbStatus);
        addField(form, gbc, row++, "Employee:", cbEmployees);
        addField(form, gbc, row++, "Type:", cbTypes);

      
        tableModel = new DefaultTableModel(
                new String[]{"ID", "Title", "Status", "Date", "Type", "Customer", "Employee"}, 0
        );
        table = new JTable(tableModel);
        table.setRowHeight(25);

        JScrollPane tableScroll = new JScrollPane(table);

       
        JButton btnAdd = new JButton("Add");
        JButton btnSearch = new JButton("Search by ID");
        JButton btnDelete = new JButton("Delete");

        JPanel buttons = new JPanel();
        buttons.add(btnAdd);
        buttons.add(btnSearch);
        buttons.add(btnDelete);

        setLayout(new BorderLayout(10, 10));
        add(form, BorderLayout.NORTH);
        add(tableScroll, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        seedData();

        btnAdd.addActionListener(e -> addComplaint());
        btnSearch.addActionListener(e -> searchComplaint());
        btnDelete.addActionListener(e -> deleteComplaint());
    }

  
    private void addField(JPanel panel, GridBagConstraints gbc,
            int y, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = y;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Complaint c : complaints) {
            tableModel.addRow(c.toRow());
        }
    }

    private void addComplaint() {
        try {
            int id = Integer.parseInt(tfId.getText());

            if (Complaint.binarySearchById(complaints, id) != null) {
                JOptionPane.showMessageDialog(this, "ID already exists!");
                return;
            }

            Complaint c = new Complaint(
                    id,
                    tfTitle.getText(),
                    cbStatus.getSelectedItem().toString(),
                    new Customer(tfCustomer.getText()),
                    (Employee) cbEmployees.getSelectedItem(),
                    (ComplaintType) cbTypes.getSelectedItem()
            );

            complaints.add(c);
            complaints.sort((a, b) -> Integer.compare(a.getId(), b.getId()));

            refreshTable();
            clearInputs();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input!");
        }
    }

    private void searchComplaint() {
        try {
            int id = Integer.parseInt(tfId.getText());
            Complaint c = Complaint.binarySearchById(complaints, id);

            JOptionPane.showMessageDialog(this,
                    c != null
                            ? "Complaint Found: " + c.toRow()[1]
                            : "Complaint Not Found");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Enter valid ID");
        }
    }

    private void deleteComplaint() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a complaint to delete");
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);
        complaints.removeIf(c -> c.getId() == id);

        refreshTable();
        clearInputs();
    }

    private void clearInputs() {
        tfId.setText("");
        tfTitle.setText("");
        tfCustomer.setText("");
        cbStatus.setSelectedIndex(0);
    }

    private void seedData() {
        cbEmployees.addItem(new Employee("Marwan Saleh", "Customer Service"));
        cbEmployees.addItem(new Employee("Salem Baker", "Technical Support"));
        cbEmployees.addItem(new Employee("Mera Ketat", "Customer Support"));

        cbTypes.addItem(new ComplaintType("Network Issue"));
        cbTypes.addItem(new ComplaintType("Billing Problem"));
        cbTypes.addItem(new ComplaintType("Service Complaint"));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(()
                -> new CIMS_Complaints().setVisible(true)
        );
    }
}
