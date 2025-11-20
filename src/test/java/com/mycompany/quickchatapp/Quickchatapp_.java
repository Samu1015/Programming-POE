/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.quickchatapp;

import java.io.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Quickchatapp_ - messaging app implementation used by the test suite.
 *
 * Notes:
 * - createMessageHash() is null-safe (handles null or blank messageContent).
 * - validateMessage() accepts messages up to length 250 (inclusive).
 * - checkRecipientCell() expects a '+' prefix and up to 10 characters total.
 */
public class Quickchatapp_ {

    // ===========================
    //      MESSAGE CLASS
    // ===========================
    public class Message {
        private String messageID;
        private int numMessagesSent;
        private String recipient;
        private String messageContent;
        private String messageHash;
        private String flag;

        public Message(String messageID, int numMessagesSent,
                       String recipient, String messageContent, String flag) {

            this.messageID = messageID;
            this.numMessagesSent = numMessagesSent;
            this.recipient = recipient;
            this.messageContent = messageContent;
            this.flag = flag;
            this.messageHash = createMessageHash();
        }

        public String getMessageID() { return messageID; }
        public int getNumMessagesSent() { return numMessagesSent; }
        public String getRecipient() { return recipient; }
        public String getMessageContent() { return messageContent; }
        public String getMessageHash() { return messageHash; }
        public String getFlag() { return flag; }

        /**
         * Validates that the message ID exists and is at most 10 characters.
         */
        public boolean checkMessageID() {
            return messageID != null && messageID.length() <= 10;
        }

        /**
         * Validates recipient cell format.
         * Returns 1 if valid, 0 otherwise.
         *
         * Rules (per test expectations):
         * - Must not be null
         * - Must start with '+'
         * - Total length must be <= 10
         * - Remaining characters after '+' must be digits
         */
        public int checkRecipientCell() {
            if (recipient == null) return 0;
            if (!recipient.startsWith("+")) return 0;
            if (recipient.length() > 10) return 0;

            String numberPart = recipient.substring(1);
            return numberPart.matches("\\d+") ? 1 : 0;
        }

        /**
         * Create a deterministic message hash string according to tests:
         * Format: firstTwoDigitsOfID + ":" + numMessagesSent + ":" + FIRSTWORD + LASTWORD
         *
         * Behaviors:
         * - Returns empty string if messageContent is null/blank or messageID is null/short.
         * - Trims whitespace and collapses words using split("\\s+").
         * - Uppercases the joined word part.
         * - For single-word messages, FIRST and LAST are the same word (so it gets repeated).
         */
        public String createMessageHash() {
            // Guard against null messageContent or invalid messageID
            if (messageContent == null || messageID == null || messageID.length() < 2) {
                return "";
            }

            String trimmed = messageContent.trim();
            if (trimmed.isEmpty()) {
                return "";
            }

            String[] words = trimmed.split("\\s+");
            if (words.length == 0) return "";

            String firstWord = words[0].toUpperCase();
            String lastWord = words[words.length - 1].toUpperCase();

            String prefix = messageID.substring(0, 2);
            String hash = prefix + ":" + numMessagesSent + ":" + firstWord + lastWord;
            return hash.toUpperCase();
        }

        /**
         * Validates message content and recipient.
         * Per tests:
         * - If content is null or length > 250 -> return "Please enter a message of less than 250 characters"
         *   (note: tests expect messages of length 250 to be accepted, so >250 is invalid)
         * - If recipient invalid -> return message mentioning "incorrectly formatted"
         * - Otherwise return "Message sent"
         */
        public String validateMessage() {
            if (messageContent == null || messageContent.length() > 250)
                return "Please enter a message of less than 250 characters";

            if (checkRecipientCell() == 0)
                return "Cell phone number is incorrectly formatted or does not contain an international code.";

            return "Message sent";
        }

        /**
         * Nicely print message details. Guard against null content when previewing.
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
            String preview = (messageContent == null) ? "" :
                    (messageContent.length() > 27 ? messageContent.substring(0, 24) + "..." : messageContent);
            System.out.printf("| Content Preview  : %-27s |\n", preview);
            System.out.println("+----------------------------------------+");
        }
    }

    // ===========================
    //       DATA STRUCTURES
    // ===========================
    private ArrayList<Message> sentMessageArray = new ArrayList<>();
    private ArrayList<Message> disregardedArray = new ArrayList<>();
    private ArrayList<Message> storedMessageArray = new ArrayList<>();
    private ArrayList<String> messageHashArray = new ArrayList<>();
    private ArrayList<String> messageIDArray = new ArrayList<>();

    private int totalMessagesCount = 0;
    private Scanner scanner = new Scanner(System.in);
    private boolean isLoggedIn = false;
    private String currentUser = "";

    private final String MESSAGES_FILE = "quickchat_messages.json";

    // ===========================
    //     CONSTRUCTOR
    // ===========================
    public Quickchatapp_() {
        loadTestData();
    }

    // ===========================
    //   TEST DATA LOADING
    // ===========================
    private void loadTestData() {
        addTestMessage("0000000001", 1, "+27834557896", "Did you get the cake?", "Sent");
        addTestMessage("0000000002", 2, "+27838884567", "Where are you? You are late!", "Stored");
        addTestMessage("0000000003", 3, "+27834484567", "I am at your gate.", "Disregard");
        addTestMessage("0000000004", 4, "0838884567", "It is dinner time!", "Sent");
        addTestMessage("0000000005", 5, "+27838884567", "Okay, leaving without you.", "Stored");
    }

    private void addTestMessage(String id, int num, String rec, String content, String flag) {
        Message m = new Message(id, num, rec, content, flag);

        if ("Sent".equals(flag)) sentMessageArray.add(m);
        if ("Stored".equals(flag)) storedMessageArray.add(m);
        if ("Disregard".equals(flag)) disregardedArray.add(m);

        messageHashArray.add(m.getMessageHash());
        messageIDArray.add(m.getMessageID());
        totalMessagesCount++;
    }

    // ===========================
    //        LOGIN SYSTEM
    // ===========================
    public boolean authenticateUser() {
        System.out.print("Enter username (must contain underscore): ");
        String username = scanner.nextLine();

        if (!username.contains("_")) return false;

        System.out.print("Enter password (min 8 chars): ");
        String password = scanner.nextLine();

        if (password.length() < 8) return false;

        currentUser = username;
        isLoggedIn = true;
        return true;
    }

    // ===========================
    //     MESSAGE SENDING
    // ===========================
    public void sendMessages() {

        System.out.print("Recipient: ");
        String recipient = scanner.nextLine();

        System.out.print("Message: ");
        String content = scanner.nextLine();

        String id = generateUniqueMessageID();
        totalMessagesCount++;

        Message msg = new Message(id, totalMessagesCount, recipient, content, "Pending");

        String validation = msg.validateMessage();
        if (!validation.equals("Message sent")) {
            System.out.println(validation);
            return;
        }

        msg.displayMessageDetails();
        processAction(msg);
    }

    private void processAction(Message msg) {
        System.out.println("1. Send\n2. Store\n3. Disregard");
        System.out.print("Action: ");

        String choice = scanner.nextLine();
        switch (choice) {
            case "1":
                msg = new Message(msg.getMessageID(), msg.getNumMessagesSent(),
                        msg.getRecipient(), msg.getMessageContent(), "Sent");
                sentMessageArray.add(msg);
                break;

            case "2":
                msg = new Message(msg.getMessageID(), msg.getNumMessagesSent(),
                        msg.getRecipient(), msg.getMessageContent(), "Stored");
                storedMessageArray.add(msg);
                break;

            case "3":
                msg = new Message(msg.getMessageID(), msg.getNumMessagesSent(),
                        msg.getRecipient(), msg.getMessageContent(), "Disregard");
                disregardedArray.add(msg);
                break;

            default:
                System.out.println("Invalid action.");
        }

        messageHashArray.add(msg.getMessageHash());
        messageIDArray.add(msg.getMessageID());
    }

    // ================================
    //  SEARCHING & DELETE FEATURES
    // ================================
    public void searchByID() {
        System.out.print("Enter message ID: ");
        String id = scanner.nextLine();

        for (Message m : getAllMessages())
            if (m.getMessageID() != null && m.getMessageID().equals(id)) {
                m.displayMessageDetails();
                return;
            }

        System.out.println("Message not found.");
    }

    public void searchByRecipient() {
        System.out.print("Recipient: ");
        String rec = scanner.nextLine();

        for (Message m : getAllMessages())
            if (m.getRecipient() != null && m.getRecipient().equals(rec))
                System.out.println("- " + (m.getMessageContent() == null ? "" : m.getMessageContent()));
    }

    public void deleteByHash() {
        System.out.print("Enter hash: ");
        String hash = scanner.nextLine();

        for (Message m : new ArrayList<>(getAllMessages())) {
            if (m.getMessageHash() != null && m.getMessageHash().equalsIgnoreCase(hash)) {
                sentMessageArray.remove(m);
                storedMessageArray.remove(m);
                disregardedArray.remove(m);
                System.out.println("Deleted.");
                return;
            }
        }

        System.out.println("Hash not found.");
    }

    // ===========================
    //      UTILITY METHODS
    // ===========================
    private String generateUniqueMessageID() {
        Random random = new Random();
        // ensure leading zeros possible by formatting 10 digits
        return String.format("%010d", Math.abs(random.nextInt()) % 1000000000);
    }

    private ArrayList<Message> getAllMessages() {
        ArrayList<Message> all = new ArrayList<>();
        all.addAll(sentMessageArray);
        all.addAll(storedMessageArray);
        all.addAll(disregardedArray);
        return all;
    }

    // ===========================
    //         MAIN MENU
    // ===========================
    public void run() {

        if (!authenticateUser()) {
            System.out.println("Login failed.");
            return;
        }

        while (true) {
            System.out.println("\n1. Send message");
            System.out.println("2. Search by ID");
            System.out.println("3. Search by recipient");
            System.out.println("4. Delete by hash");
            System.out.println("0. Exit");
            System.out.print("Choice: ");

            switch (scanner.nextLine()) {
                case "1": sendMessages(); break;
                case "2": searchByID(); break;
                case "3": searchByRecipient(); break;
                case "4": deleteByHash(); break;
                case "0": return;
                default: System.out.println("Invalid.");
            }
        }
    }

    // ===========================
    //        MAIN METHOD
    // ===========================
    public static void main(String[] args) {
        new Quickchatapp_().run();
    }
}