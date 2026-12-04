/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DEMO;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
/**
 *
 * @author User
 */
public class UserManager {
    private static final String FILE_NAME = "users.txt";

    // Check if user exists and validate password
    // Returns: 1 for Success, 2 for Wrong Password, 3 for User Not Found
    public static int validateLogin(String inputUser, String inputPass) {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            createDefaultFile();
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    String username = parts[0].trim();
                    String password = parts[1].trim();

                    if (username.equals(inputUser)) {
                        if (password.equals(inputPass)) {
                            return 1; // Success
                        } else {
                            return 2; // Wrong Password
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return 3; // Username not found / Account doesn't exist
    }

    // Register a new user and append to the text file
    public static boolean registerUser(String inputUser, String inputPass) {
        File file = new File(FILE_NAME);
        
        // First check if user already exists
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 1 && parts[0].trim().equals(inputUser)) {
                    return false; // Username already taken
                }
            }
        } catch (IOException e) {
            // File might not exist yet, which is fine
        }

        // Append new account to text file
        try (PrintWriter writer = new PrintWriter(new FileWriter(file, true))) {
            writer.println(inputUser + "," + inputPass);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private static void createDefaultFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            writer.println("student,1234");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
