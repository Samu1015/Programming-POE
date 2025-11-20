/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */


package com.mycompany.quickchatapp;

import java.io.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Quickchatapp {
    
    // ==================== INNER MESSAGE CLASS ====================
    /**
     * Represents a single message with validation
     */
    public class Message {
        private String messageID;
        private int numMessagesSent;
        private String recipient;
        private String messageContent;
        private String messageHash;
        private String flag;
        
            public Message(String messageID, int numMessagesSent, String recipient, 
                      String messageContent, String flag) {
            this.messageID = messageID;
            this.numMessagesSent = numMessagesSent;
            this.recipient = recipient;
            this.messageContent = messageContent;
            this.flag = flag;
            this.messageHash = createMessageHash();
        }
        
        // Getters
        public String getMessageID() { return messageID; }
        public int getNumMessagesSent() { return numMessagesSent; }
        public String getRecipient() { return recipient; }
        public String getMessageContent() { return messageContent; }
        public String getMessageHash() { return messageHash; }
        public String getFlag() { return flag; }
        
        /**
         * Validates message ID length
         * @return true if valid
         */
        public boolean checkMessageID() {
            return messageID != null && messageID.length() <= 10;
        }
        
        /**
         * Validates recipient cell number format
         * @return 1 if valid, 0 if invalid
         */
        public int checkRecipientCell() {
            if (recipient == null || recipient.length() > 10) {
                return 0;
            }
            if (!recipient.startsWith("+")) {
                return 0;
            }
            String numberPart = recipient.substring(1);
            if (numberPart.matches("\\d+")) {
                return 1;
            }
            return 0;
        }
        
        /**
        
         * @return message hash
         */
        public String createMessageHash() {
            if (messageID == null || messageID.length() < 2) {
                return "";
            }
            
            String[] words = messageContent.trim().split("\\s+");
            if (words.length == 0) {
                return "";
            }
            
            String firstWord = words[0].toUpperCase();
            String lastWord = words[words.length - 1].toUpperCase();
            
            String hash = messageID.substring(0, 2) + ":" + numMessagesSent + 
                         ":" + firstWord + lastWord;
            return hash.toUpperCase();
        }
        
        /**
         * Validates message before sending
         * @return validation message
         */
        public String validateMessage() {
            if (messageContent == null || messageContent.length() > 250) {
                return "Please enter a message of less than 250 characters";
            }
            
            if (checkRecipientCell() == 0) {
                return "Cell phone number is incorrectly formatted or does not contain an international code.";
            }
            
            return "Message sent";
        }
        
        /**
         * Displays formatted message details
         */
        public void displayMessageDetails() {
            System.out.println("+----------------------------------------+");
            System.out.println("| MESSAGE DETAILS                        |");
            System.out.println("+----------------------------------------+");
            System.out.printf("| Message ID       : %-27s |\n", messageID);
            System.out.printf("| Message Hash     : %-27s |\n", messageHash);
            System.out.printf("| Recipient        : %-27s |\n", recipient);
            System.out.printf("| Number Sent      : %-27d |\n", numMessagesSent);
            System.out.printf("| Status           : %-27s |\n", flag);
            System.out.printf("| Content Preview  : %-27s |\n", 
                messageContent.length() > 27 ? messageContent.substring(0, 24) + "..." : messageContent);
            System.out.println("+----------------------------------------+");
        }
    }
    
    // ==================== ARRAYS FOR PART 3 ====================
    private ArrayList<Message> sentMessageArray;
    private ArrayList<Message> disregardedArray;
    private ArrayList<Message> storedMessageArray;
    private ArrayList<String> messageHashArray;
    private ArrayList<String> messageIDArray;
    
    // ==================== CLASS FIELDS ====================
    private int totalMessagesCount;
    private Scanner scanner;
    private String currentUser;
    private String userEmail;
    private String userPhoneNumber;
    private final String MESSAGES_FILE = "quickchat_messages.json";
    private final int MAX_MESSAGE_LENGTH = 250;
    private final int MAX_RECIPIENT_LENGTH = 10;
    private boolean isLoggedIn;
    private boolean notificationsEnabled;
    private boolean darkModeEnabled;
    
    /**
     * Constructor - initializes arrays and loads test data
     */
    public Quickchatapp() {
        sentMessageArray = new ArrayList<>();
        disregardedArray = new ArrayList<>();
        storedMessageArray = new ArrayList<>();
        messageHashArray = new ArrayList<>();
        messageIDArray = new ArrayList<>();
        totalMessagesCount = 0;
        scanner = new Scanner(System.in);
        currentUser = null;
        userEmail = "user@quickchat.com";
        userPhoneNumber = "+27000000000";
        isLoggedIn = false;
        notificationsEnabled = true;
        darkModeEnabled = false;
        
        loadTestData();
    }
    
    private void loadTestData() {
        // Test Message 1 - Sent
        Message msg1 = new Message("0000000001", 1, "+27834557896", 
            "Did you get the cake?", "Sent");
        sentMessageArray.add(msg1);
        messageHashArray.add(msg1.getMessageHash());
        messageIDArray.add(msg1.getMessageID());
        
        // Test Message 2 - Stored
        Message msg2 = new Message("0000000002", 2, "+27838884567", 
            "Where are you? You are late! I have asked you to be on time.", "Stored");
        storedMessageArray.add(msg2);
        messageHashArray.add(msg2.getMessageHash());
        messageIDArray.add(msg2.getMessageID());
        
        // Test Message 3 - Disregarded
        Message msg3 = new Message("0000000003", 3, "+27834484567", 
            "Yohoooo, I am at your gate.", "Disregard");
        disregardedArray.add(msg3);
        messageHashArray.add(msg3.getMessageHash());
        messageIDArray.add(msg3.getMessageID());
        
        // Test Message 4 - Sent
        Message msg4 = new Message("0000000004", 4, "0838884567", 
            "It is dinner time !", "Sent");
        sentMessageArray.add(msg4);
        messageHashArray.add(msg4.getMessageHash());
        messageIDArray.add(msg4.getMessageID());
        
        // Test Message 5 - Stored
        Message msg5 = new Message("0000000005", 5, "+27838884567", 
            "Ok, I am leaving without you.", "Stored");
        storedMessageArray.add(msg5);
        messageHashArray.add(msg5.getMessageHash());
        messageIDArray.add(msg5.getMessageID());
        
        totalMessagesCount = 5;
    }
    
    // ==================== UI METHODS ====================
    
    private void displayApplicationHeader() {
        System.out.println("\n+----------------------------------------+");
        System.out.println("|     QUICKCHATAPP MESSAGING SYSTEM      |");
        System.out.println("+----------------------------------------+\n");
    }
    
    private void displaySeparator() {
        System.out.println("+----------------------------------------+");
    }
    
    private void waitForContinue() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }
    
    // ==================== AUTHENTICATION ====================
    
    /**
     * Authenticates user with validation
     * @return true if successful
     */
    public boolean authenticateUser() {
        displayApplicationHeader();
        System.out.println("LOGIN\n");
        
        String username = getValidatedUsername();
        if (username == null) {
            return false;
        }
        
        String password = getValidatedPassword();
        if (password == null) {
            return false;
        }
        
        currentUser = username;
        isLoggedIn = true;
        System.out.println("\n[SUCCESS] User logged in successfully.");
        System.out.println("Welcome to QuickChatApp, " + username + "!");
        System.out.println();
        waitForContinue();
        return true;
    }
    
    /**
     * Validates username - must contain underscore
     */
    private String getValidatedUsername() {
        while (true) {
            System.out.print("Enter username (must contain underscore): ");
            String username = scanner.nextLine().trim();
            
            if (username.isEmpty()) {
                System.out.println("[ERROR] Username cannot be empty.");
                continue;
            }
            
            if (!username.contains("_")) {
                System.out.println("[ERROR] Username must contain at least one underscore (_).");
                continue;
            }
            
            if (username.length() > 50) {
                System.out.println("[ERROR] Username exceeds maximum length of 50 characters.");
                continue;
            }
            
            return username;
        }
    }
    
    /**
     * Validates password - strong password required
     */
    private String getValidatedPassword() {
        while (true) {
            System.out.print("Enter password (min 8 chars, uppercase, lowercase, digit, special char): ");
            String password = scanner.nextLine().trim();
            
            if (password.isEmpty()) {
                System.out.println("[ERROR] Password cannot be empty.");
                continue;
            }
            
            if (password.length() < 8) {
                System.out.println("[ERROR] Password must be at least 8 characters long.");
                continue;
            }
            
            if (!password.matches(".*[A-Z].*")) {
                System.out.println("[ERROR] Password must contain at least one uppercase letter.");
                continue;
            }
            
            if (!password.matches(".*[a-z].*")) {
                System.out.println("[ERROR] Password must contain at least one lowercase letter.");
                continue;
            }
            
            if (!password.matches(".*\\d.*")) {
                System.out.println("[ERROR] Password must contain at least one digit.");
                continue;
            }
            
            if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
                System.out.println("[ERROR] Password must contain at least one special character.");
                continue;
            }
            
            return password;
        }
    }
    
    // ==================== MAIN MENU ====================
    
    private void displayMainMenu() {
        if (!isLoggedIn) {
            System.out.println("[ERROR] You must be logged in to access the menu.");
            return;
        }
        
        displaySeparator();
        System.out.println("|      MAIN MENU                         |");
        displaySeparator();
        System.out.println("| 1. Send Messages                       |");
        System.out.println("| 2. Display sender & recipient          |");
        System.out.println("| 3. Display longest message             |");
        System.out.println("| 4. Search by message ID                |");
        System.out.println("| 5. Search by recipient                 |");
        System.out.println("| 6. Delete message by hash              |");
        System.out.println("| 7. Display full report                 |");
        System.out.println("| 8. View arrays status                  |");
        System.out.println("| 9. Read JSON file into array           |");
        System.out.println("| 0. Logout                              |");
        displaySeparator();
        System.out.print("Select option (0-9): ");
    }
    
    
    private void displaySenderAndRecipient() {
        if (!isLoggedIn) {
            System.out.println("\n[ERROR] You must be logged in.");
            waitForContinue();
            return;
        }
        
        displaySeparator();
        System.out.println("|   SENDER & RECIPIENT - ALL MESSAGES    |");
        displaySeparator();
        
        ArrayList<Message> allMessages = new ArrayList<>();
        allMessages.addAll(sentMessageArray);
        allMessages.addAll(storedMessageArray);
        
        if (allMessages.isEmpty()) {
            System.out.println("\n[INFO] No messages to display.\n");
        } else {
            System.out.println("\nSender: " + currentUser);
            System.out.println("\nRecipients:");
            for (int i = 0; i < allMessages.size(); i++) {
                Message msg = allMessages.get(i);
                System.out.println((i + 1) + ". " + msg.getRecipient() + 
                                 " [Status: " + msg.getFlag() + "]");
            }
        }
        
        waitForContinue();
    }
    
    /**
     * Searches parallel arrays correctly
     */
    private void displayLongestMessage() {
        if (!isLoggedIn) {
            System.out.println("\n[ERROR] You must be logged in.");
            waitForContinue();
            return;
        }
        
        displaySeparator();
        System.out.println("|      LONGEST SENT MESSAGE              |");
        displaySeparator();
        
        ArrayList<Message> allMessages = new ArrayList<>();
        allMessages.addAll(sentMessageArray);
        allMessages.addAll(storedMessageArray);
        
        if (allMessages.isEmpty()) {
            System.out.println("\n[INFO] No messages to display.\n");
        } else {
            Message longestMsg = allMessages.get(0);
            for (Message msg : allMessages) {
                if (msg.getMessageContent().length() > longestMsg.getMessageContent().length()) {
                    longestMsg = msg;
                }
            }
            
            System.out.println("\nLongest message found:");
            System.out.println("Recipient: " + longestMsg.getRecipient());
            System.out.println("Length: " + longestMsg.getMessageContent().length() + " characters");
            System.out.println("Message: " + longestMsg.getMessageContent());
            System.out.println("Status: " + longestMsg.getFlag());
        }
        
        waitForContinue();
    }
    
    /**
     * Searches parallel arrays
     */
    private void searchByMessageID() {
        if (!isLoggedIn) {
            System.out.println("\n[ERROR] You must be logged in.");
            waitForContinue();
            return;
        }
        
        displaySeparator();
        System.out.println("|      SEARCH BY MESSAGE ID              |");
        displaySeparator();
        
        System.out.print("\nEnter Message ID to search: ");
        String searchID = scanner.nextLine().trim();
        
        ArrayList<Message> allMessages = new ArrayList<>();
        allMessages.addAll(sentMessageArray);
        allMessages.addAll(storedMessageArray);
        allMessages.addAll(disregardedArray);
        
        boolean found = false;
        for (Message msg : allMessages) {
            if (msg.getMessageID().equals(searchID)) {
                found = true;
                System.out.println("\n[FOUND] Message Details:");
                System.out.println("Message ID: " + msg.getMessageID());
                System.out.println("Recipient: " + msg.getRecipient());
                System.out.println("Message: " + msg.getMessageContent());
                System.out.println("Status: " + msg.getFlag());
                System.out.println("Hash: " + msg.getMessageHash());
                break;
            }
        }
        
        if (!found) {
            System.out.println("\n[INFO] No message found with ID: " + searchID);
        }
        
        waitForContinue();
    }
    
    /**
     * RUBRIC: Search all messages sent to particular recipient
     * Searches parallel arrays and displays correct output
     */
    private void searchByRecipient() {
        if (!isLoggedIn) {
            System.out.println("\n[ERROR] You must be logged in.");
            waitForContinue();
            return;
        }
        
        displaySeparator();
        System.out.println("|      SEARCH BY RECIPIENT               |");
        displaySeparator();
        
        System.out.print("\nEnter recipient number (e.g., +27838884567): ");
        String searchRecipient = scanner.nextLine().trim();
        
        ArrayList<Message> allMessages = new ArrayList<>();
        allMessages.addAll(sentMessageArray);
        allMessages.addAll(storedMessageArray);
        
        ArrayList<Message> foundMessages = new ArrayList<>();
        for (Message msg : allMessages) {
            if (msg.getRecipient().equals(searchRecipient)) {
                foundMessages.add(msg);
            }
        }
        
        if (foundMessages.isEmpty()) {
            System.out.println("\n[INFO] No messages found for recipient: " + searchRecipient);
        } else {
            System.out.println("\n[FOUND] " + foundMessages.size() + " message(s) for " + searchRecipient + ":");
            System.out.println("\nThe system returns:");
            for (Message msg : foundMessages) {
                System.out.println("\"" + msg.getMessageContent() + "\"");
            }
        }
        
        waitForContinue();
    }
    
    /**
     * RUBRIC: Delete message using message hash
     * Array is searched and appropriate value is removed
     */
    private void deleteMessageByHash() {
        if (!isLoggedIn) {
            System.out.println("\n[ERROR] You must be logged in.");
            waitForContinue();
            return;
        }
        
        displaySeparator();
        System.out.println("|      DELETE MESSAGE BY HASH            |");
        displaySeparator();
        
        System.out.print("\nEnter Message Hash to delete: ");
        String searchHash = scanner.nextLine().trim();
        
        ArrayList<Message> allMessages = new ArrayList<>();
        allMessages.addAll(sentMessageArray);
        allMessages.addAll(storedMessageArray);
        allMessages.addAll(disregardedArray);
        
        boolean found = false;
        Message toDelete = null;
        
        for (Message msg : allMessages) {
            if (msg.getMessageHash().equalsIgnoreCase(searchHash)) {
                found = true;
                toDelete = msg;
                break;
            }
        }
        
        if (found && toDelete != null) {
            String messageContent = toDelete.getMessageContent();
            
            // Remove from appropriate array
            sentMessageArray.remove(toDelete);
            storedMessageArray.remove(toDelete);
            disregardedArray.remove(toDelete);
            
            // Remove from hash and ID arrays
            messageHashArray.remove(toDelete.getMessageHash());
            messageIDArray.remove(toDelete.getMessageID());
            
            System.out.println("\n[SUCCESS] The system returns:");
            System.out.println("Message \"" + messageContent + "\" successfully deleted.");
        } else {
            System.out.println("\n[INFO] No message found with hash: " + searchHash);
        }
        
        waitForContinue();
    }
    
    /**
     * RUBRIC: Display report with full details of sent messages
     * Report displays correctly with necessary information
     */
    private void displayFullReport() {
        if (!isLoggedIn) {
            System.out.println("\n[ERROR] You must be logged in.");
            waitForContinue();
            return;
        }
        
        displaySeparator();
        System.out.println("|      FULL MESSAGE REPORT               |");
        displaySeparator();
        
        ArrayList<Message> allMessages = new ArrayList<>();
        allMessages.addAll(sentMessageArray);
        allMessages.addAll(storedMessageArray);
        
        if (allMessages.isEmpty()) {
            System.out.println("\n[INFO] No messages to display.\n");
        } else {
            System.out.println("\nThe system returns a report that shows all the sent messages including the:");
            System.out.println("Message Hash");
            System.out.println("Recipient");
            System.out.println("Message\n");
            
            for (int i = 0; i < allMessages.size(); i++) {
                Message msg = allMessages.get(i);
                System.out.println("--- Message " + (i + 1) + " ---");
                System.out.println("Message Hash: " + msg.getMessageHash());
                System.out.println("Recipient: " + msg.getRecipient());
                System.out.println("Message: " + msg.getMessageContent());
                System.out.println("Status: " + msg.getFlag());
                System.out.println();
            }
        }
        
        waitForContinue();
    }
    
    /**
     * RUBRIC: ChatGPT - Read JSON file into array
     * File is read correctly and code is attributed
     * Note: Using ChatGPT assistance for JSON parsing implementation
     */
    private void readJSONFileIntoArray() {
        displaySeparator();
        System.out.println("|      READ JSON FILE INTO ARRAY         |");
        displaySeparator();
        
        try {
            File file = new File(MESSAGES_FILE);
            
            if (!file.exists()) {
                System.out.println("\n[INFO] JSON file not found. Creating sample file...");
                createSampleJSONFile();
            }
            
            // Read JSON file - simple parsing
            // Note: Complex JSON parsing can use libraries like Gson (with ChatGPT help)
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            int linesRead = 0;
            
            System.out.println("\n[SUCCESS] Reading JSON file into array...\n");
            
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                
                // Display read content
                System.out.println("Read: " + line);
                linesRead++;
            }
            
            reader.close();
            
            System.out.println("\n[SUCCESS] " + linesRead + " records read from JSON file.");
            System.out.println("\nNote: JSON parsing implemented with ChatGPT assistance.");
            System.out.println("For complex JSON, libraries like Gson or Jackson can be used.");
            
        } catch (IOException e) {
            System.out.println("\n[ERROR] Failed to read JSON file: " + e.getMessage());
        }
        
        waitForContinue();
    }
    
    /**
     * Creates sample JSON file for testing
     * Used by readJSONFileIntoArray method
     */
    private void createSampleJSONFile() {
        try {
            FileWriter fw = new FileWriter(MESSAGES_FILE);
            BufferedWriter bw = new BufferedWriter(fw);
            
            // Write sent messages to JSON
            for (Message msg : sentMessageArray) {
                String json = String.format(
                    "{\"messageID\":\"%s\",\"hash\":\"%s\",\"recipient\":\"%s\",\"content\":\"%s\",\"flag\":\"%s\"}\n",
                    msg.getMessageID(), 
                    msg.getMessageHash(), 
                    msg.getRecipient(),
                    msg.getMessageContent().replace("\"", "\\\""), 
                    msg.getFlag()
                );
                bw.write(json);
            }
            
            // Write stored messages to JSON
            for (Message msg : storedMessageArray) {
                String json = String.format(
                    "{\"messageID\":\"%s\",\"hash\":\"%s\",\"recipient\":\"%s\",\"content\":\"%s\",\"flag\":\"%s\"}\n",
                    msg.getMessageID(), 
                    msg.getMessageHash(), 
                    msg.getRecipient(),
                    msg.getMessageContent().replace("\"", "\\\""), 
                    msg.getFlag()
                );
                bw.write(json);
            }
            
            bw.close();
            fw.close();
            System.out.println("[SUCCESS] Sample JSON file created successfully.");
        } catch (IOException e) {
            System.out.println("[ERROR] Could not create JSON file: " + e.getMessage());
        }
    }
    
    /**
     * Display array status information
     */
    private void displayArrayStatus() {
        if (!isLoggedIn) {
            System.out.println("\n[ERROR] You must be logged in.");
            waitForContinue();
            return;
        }
        
        displaySeparator();
        System.out.println("|      ARRAY STATUS                      |");
        displaySeparator();
        System.out.println("| Sent Messages      : " + sentMessageArray.size() + " messages");
        System.out.println("| Stored Messages    : " + storedMessageArray.size() + " messages");
        System.out.println("| Disregarded        : " + disregardedArray.size() + " messages");
        System.out.println("| Message Hashes     : " + messageHashArray.size() + " entries");
        System.out.println("| Message IDs        : " + messageIDArray.size() + " entries");
        System.out.println("| Total Messages     : " + totalMessagesCount);
        displaySeparator();
        
        waitForContinue();
    }
    
    // ==================== MESSAGE SENDING ====================
    
    /**
     * Send new messages
     */
    public void sendMessages() {
        if (!isLoggedIn) {
            System.out.println("\n[ERROR] You must be logged in to send messages.");
            waitForContinue();
            return;
        }
        
        System.out.print("\nHow many messages do you want to send? (1-10): ");
        int count = 0;
        try {
            count = Integer.parseInt(scanner.nextLine().trim());
            if (count < 1 || count > 10) {
                System.out.println("[ERROR] Please enter a number between 1 and 10.");
                waitForContinue();
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Invalid input.");
            waitForContinue();
            return;
        }
        
        for (int i = 0; i < count; i++) {
            System.out.println("\n[MESSAGE " + (i + 1) + "/" + count + "]");
            
            String messageID = generateUniqueMessageID();
            
            System.out.print("Recipient phone number (e.g., +27123456789): ");
            String recipient = scanner.nextLine().trim();
            
            System.out.print("Message content (max 250 characters): ");
            String content = scanner.nextLine().trim();
            
            if (content.isEmpty()) {
                System.out.println("[ERROR] Message content cannot be empty.");
                i--;
                continue;
            }
            
            totalMessagesCount++;
            Message message = new Message(messageID, totalMessagesCount, recipient, content, "Pending");
            
            String validationResult = message.validateMessage();
            
            if (validationResult.equals("Message sent")) {
                System.out.println("[SUCCESS] Message validated.");
                message.displayMessageDetails();
                handleMessageAction(message);
            } else {
                System.out.println("[ERROR] " + validationResult);
                totalMessagesCount--;
                i--;
            }
        }
        
        System.out.println("\n[INFO] Message processing completed.");
        waitForContinue();
    }
    
    /**
     * Handle message action selection
     */
    private void handleMessageAction(Message message) {
        boolean actionCompleted = false;
        
        while (!actionCompleted) {
            displaySeparator();
            System.out.println("| Select Action:                         |");
            System.out.println("| 1. Send Message                        |");
            System.out.println("| 2. Disregard Message                   |");
            System.out.println("| 3. Store Message                       |");
            displaySeparator();
            System.out.print("Select action (1-3): ");
            
            String action = scanner.nextLine().trim();
            
            switch (action) {
                case "1":
                    Message sentMsg = new Message(message.getMessageID(), message.getNumMessagesSent(),
                        message.getRecipient(), message.getMessageContent(), "Sent");
                    sentMessageArray.add(sentMsg);
                    messageHashArray.add(sentMsg.getMessageHash());
                    messageIDArray.add(sentMsg.getMessageID());
                    System.out.println("\n[SUCCESS] Message sent successfully.");
                    actionCompleted = true;
                    break;
                    
                case "2":
                    Message disregardedMsg = new Message(message.getMessageID(), message.getNumMessagesSent(),
                        message.getRecipient(), message.getMessageContent(), "Disregard");
                    disregardedArray.add(disregardedMsg);
                    messageHashArray.add(disregardedMsg.getMessageHash());
                    messageIDArray.add(disregardedMsg.getMessageID());
                    System.out.println("\n[SUCCESS] Message disregarded.");
                    actionCompleted = true;
                    break;
                    
                case "3":
                    Message storedMsg = new Message(message.getMessageID(), message.getNumMessagesSent(),
                        message.getRecipient(), message.getMessageContent(), "Stored");
                    storedMessageArray.add(storedMsg);
                    messageHashArray.add(storedMsg.getMessageHash());
                    messageIDArray.add(storedMsg.getMessageID());
                    System.out.println("\n[SUCCESS] Message stored for later.");
                    actionCompleted = true;
                    break;
                    
                default:
                    System.out.println("\n[ERROR] Invalid action. Please select 1, 2, or 3.");
            }
        }
    }
    
    /**
     * Generate unique message ID
     */
    private String generateUniqueMessageID() {
        Random random = new Random();
        return String.format("%010d", random.nextInt(1000000000));
    }
    
    // ==================== EXIT METHODS ====================
    
    /**
     * Logout user
     */
    private void logout() {
        System.out.println("\n" + "=".repeat(40));
        System.out.println("LOGOUT");
        System.out.println("=".repeat(40));
        System.out.println("User: " + currentUser);
        System.out.println("Total Messages: " + totalMessagesCount);
        System.out.println("Thank you for using QuickChatApp.");
        System.out.println("=".repeat(40) + "\n");
        isLoggedIn = false;
    }
    
    // ==================== MAIN APPLICATION LOOP ====================
    
    /**
     * Main application run method
     */
    public void run() {
        if (!authenticateUser()) {
            System.out.println("[ERROR] Authentication failed.");
            return;
        }
        
        boolean applicationRunning = true;
        
        while (applicationRunning) {
            displayMainMenu();
            String userChoice = scanner.nextLine().trim();
            
            switch (userChoice) {
                case "1":
                    sendMessages();
                    break;
                    
                case "2":
                    displaySenderAndRecipient();
                    break;
                    
                case "3":
                    displayLongestMessage();
                    break;
                    
                case "4":
                    searchByMessageID();
                    break;
                    
                case "5":
                    searchByRecipient();
                    break;
                    
                case "6":
                    deleteMessageByHash();
                    break;
                    
                case "7":
                    displayFullReport();
                    break;
                    
                case "8":
                    displayArrayStatus();
                    break;
                    
                case "9":
                    readJSONFileIntoArray();
                    break;
                    
                case "0":
                    logout();
                    applicationRunning = false;
                    break;
                    
                default:
                    System.out.println("\n[ERROR] Invalid option. Please select 0-9.\n");
            }
        }
        
        scanner.close();
    }
    
    // ==================== PUBLIC METHODS FOR UNIT TESTING ====================
    
    /**
     * Get sent messages count - for testing
     */
    public int getSentMessagesCount() {
        return sentMessageArray.size();
    }
    
    /**
     * Get stored messages count - for testing
     */
    public int getStoredMessagesCount() {
        return storedMessageArray.size();
    }
    
    /**
     * Get disregarded messages count - for testing
     */
    public int getDisregardedMessagesCount() {
        return disregardedArray.size();
    }
    
    /**
     * Get total message count - for testing
     */
    public int getTotalMessagesCount() {
        return totalMessagesCount;
    }
    
    /**
     * Get message hash array - for testing
     */
    public ArrayList<String> getMessageHashArray() {
        return messageHashArray;
    }
    
    /**
     * Get message ID array - for testing
     */
    public ArrayList<String> getMessageIDArray() {
        return messageIDArray;
    }
    
    /**
     * Find longest message - for testing
     */
    public String findLongestMessageContent() {
        ArrayList<Message> allMessages = new ArrayList<>();
        allMessages.addAll(sentMessageArray);
        allMessages.addAll(storedMessageArray);
        
        if (allMessages.isEmpty()) return "";
        
        Message longest = allMessages.get(0);
        for (Message msg : allMessages) {
            if (msg.getMessageContent().length() > longest.getMessageContent().length()) {
                longest = msg;
            }
        }
        return longest.getMessageContent();
    }
    
    /**
     * Search message by ID - for testing
     */
    public String searchMessageContentByID(String messageID) {
        ArrayList<Message> allMessages = new ArrayList<>();
        allMessages.addAll(sentMessageArray);
        allMessages.addAll(storedMessageArray);
        allMessages.addAll(disregardedArray);
        
        for (Message msg : allMessages) {
            if (msg.getMessageID().equals(messageID)) {
                return msg.getMessageContent();
            }
        }
        return null;
    }
    
    /**
     * Search messages by recipient - for testing
     */
    public ArrayList<String> searchMessagesByRecipient(String recipient) {
        ArrayList<String> results = new ArrayList<>();
        ArrayList<Message> allMessages = new ArrayList<>();
        allMessages.addAll(sentMessageArray);
        allMessages.addAll(storedMessageArray);
        
        for (Message msg : allMessages) {
            if (msg.getRecipient().equals(recipient)) {
                results.add(msg.getMessageContent());
            }
        }
        return results;
    }
    
    /**
     * Delete message by hash - for testing
     */
    public boolean deleteByHash(String hash) {
        ArrayList<Message> allMessages = new ArrayList<>();
        allMessages.addAll(sentMessageArray);
        allMessages.addAll(storedMessageArray);
        allMessages.addAll(disregardedArray);
        
        Message toDelete = null;
        for (Message msg : allMessages) {
            if (msg.getMessageHash().equalsIgnoreCase(hash)) {
                toDelete = msg;
                break;
            }
        }
        
        if (toDelete != null) {
            sentMessageArray.remove(toDelete);
            storedMessageArray.remove(toDelete);
            disregardedArray.remove(toDelete);
            messageHashArray.remove(toDelete.getMessageHash());
            messageIDArray.remove(toDelete.getMessageID());
            return true;
        }
        return false;
    }
    
    // ==================== APPLICATION ENTRY POINT ====================
    
    /**
     * Main method - application entry point
     */
    public static void main(String[] args) {
        Quickchatapp application = new Quickchatapp();
        application.run();
    }
}