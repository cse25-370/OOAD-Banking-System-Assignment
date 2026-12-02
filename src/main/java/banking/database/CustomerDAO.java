
package banking.database;

import banking.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public void save(Customer customer) {

        String sql = """
            INSERT INTO customers (
                customer_id, first_name, surname, address,
                phone_number, identity_card, email,
                username, password, registered
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, customer.getCustomerId());
            statement.setString(2, customer.getFirstName());
            statement.setString(3, customer.getSurname());
            statement.setString(4, customer.getAddress());
            statement.setString(5, customer.getPhoneNumber());
            statement.setString(6, customer.getIdentityCard());
            statement.setString(7, customer.getEmail());
            statement.setString(8, customer.getUsername());
            statement.setString(9, customer.getPassword());
            statement.setInt(10, customer.isRegistered() ? 1 : 0);

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Could not save customer: " + e.getMessage(), e
            );
        }
    }

    public List<Customer> findAll() {

        List<Customer> customers = new ArrayList<>();

        String sql = "SELECT * FROM customers";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Customer customer = new Customer(
                    result.getString("first_name"),
                    result.getString("surname"),
                    result.getString("address"),
                    result.getString("phone_number"),
                    result.getString("identity_card"),
                    result.getString("email"),
                    result.getString("username"),
                    result.getString("password"),
                    result.getString("customer_id"),
                    result.getInt("registered") == 1
                );

                customers.add(customer);
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Could not load customers: " + e.getMessage(), e
            );
        }

        return customers;
    }
}
