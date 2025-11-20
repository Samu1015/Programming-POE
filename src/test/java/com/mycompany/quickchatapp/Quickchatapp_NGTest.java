/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author RC_Student_Lab
 */

package com.mycompany.quickchatapp;

import static org.testng.Assert.*;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

/**
 * Complete TestNG Test Suite for QuickChat Messaging System
 * Tests all functionality of Quickchatapp_ class
 */
public class Quickchatapp_NGTest {
    
    private Quickchatapp_ quickChat;
    private Quickchatapp_.Message testMessage;
    
    public Quickchatapp_NGTest() {
    }
    
    @BeforeClass
    public static void setUpClass() throws Exception {
        System.out.println("===== QuickChat Test Suite Starting =====");
    }
    
    @AfterClass
    public static void tearDownClass() throws Exception {
        System.out.println("===== QuickChat Test Suite Completed =====");
    }
    
    @BeforeMethod
    public void setUpMethod() throws Exception {
        quickChat = new Quickchatapp_();
        testMessage = quickChat.new Message("1234567890", 1, "+271234567", "Hello World", "Sent");
        System.out.println("Test setup completed");
    }
    
    @AfterMethod
    public void tearDownMethod() throws Exception {
        quickChat = null;
        testMessage = null;
        System.out.println("Test cleanup completed");
    }
    
    // ==================== MESSAGE CLASS - ID VALIDATION TESTS ====================
    
    @Test(description = "Test checkMessageID with valid 10-digit ID")
    public void testCheckMessageIDValid() {
        System.out.println("checkMessageID - Valid ID");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "+271234567", "Test", "Sent");
        assertTrue(msg.checkMessageID(), "Message ID with 10 digits should be valid");
    }
    
    @Test(description = "Test checkMessageID with short valid ID")
    public void testCheckMessageIDShort() {
        System.out.println("checkMessageID - Short ID");
        Quickchatapp_.Message msg = quickChat.new Message("12345", 1, "+271234567", "Test", "Sent");
        assertTrue(msg.checkMessageID(), "Short ID should still be valid");
    }
    
    @Test(description = "Test checkMessageID with ID exceeding 10 characters")
    public void testCheckMessageIDTooLong() {
        System.out.println("checkMessageID - Too Long ID");
        Quickchatapp_.Message msg = quickChat.new Message("12345678901", 1, "+271234567", "Test", "Sent");
        assertFalse(msg.checkMessageID(), "ID longer than 10 chars should be invalid");
    }
    
    @Test(description = "Test checkMessageID with null ID")
    public void testCheckMessageIDNull() {
        System.out.println("checkMessageID - Null ID");
        Quickchatapp_.Message msg = quickChat.new Message(null, 1, "+271234567", "Test", "Sent");
        assertFalse(msg.checkMessageID(), "Null ID should be invalid");
    }
    
    @Test(description = "Test checkMessageID with empty string")
    public void testCheckMessageIDEmpty() {
        System.out.println("checkMessageID - Empty ID");
        Quickchatapp_.Message msg = quickChat.new Message("", 1, "+271234567", "Test", "Sent");
        assertTrue(msg.checkMessageID(), "Empty ID should be valid (length 0 <= 10)");
    }
    
    // ==================== RECIPIENT VALIDATION TESTS ====================
    
    @Test(description = "Test checkRecipientCell with valid format")
    public void testCheckRecipientCellValid() {
        System.out.println("checkRecipientCell - Valid Format");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "+271234567", "Test", "Sent");
        assertEquals(msg.checkRecipientCell(), 1, "Valid recipient should return 1");
    }
    
    @Test(description = "Test checkRecipientCell without + prefix")
    public void testCheckRecipientCellNoPlus() {
        System.out.println("checkRecipientCell - No Plus Sign");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "271234567", "Test", "Sent");
        assertEquals(msg.checkRecipientCell(), 0, "Recipient without + should return 0");
    }
    
    @Test(description = "Test checkRecipientCell exceeding length")
    public void testCheckRecipientCellTooLong() {
        System.out.println("checkRecipientCell - Too Long");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "+271234567890", "Test", "Sent");
        assertEquals(msg.checkRecipientCell(), 0, "Recipient over 10 chars should return 0");
    }
    
    @Test(description = "Test checkRecipientCell with non-numeric digits")
    public void testCheckRecipientCellNonNumeric() {
        System.out.println("checkRecipientCell - Non-numeric");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "+27ABC1234", "Test", "Sent");
        assertEquals(msg.checkRecipientCell(), 0, "Non-numeric recipient should return 0");
    }
    
    @Test(description = "Test checkRecipientCell with null recipient")
    public void testCheckRecipientCellNull() {
        System.out.println("checkRecipientCell - Null");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, null, "Test", "Sent");
        assertEquals(msg.checkRecipientCell(), 0, "Null recipient should return 0");
    }
    
    @Test(description = "Test checkRecipientCell with exactly 10 characters")
    public void testCheckRecipientCellExactLength() {
        System.out.println("checkRecipientCell - Exact Length");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "+27123456", "Test", "Sent");
        assertEquals(msg.checkRecipientCell(), 1, "10-character recipient should be valid");
    }
    
    @Test(description = "Test checkRecipientCell with minimum valid length")
    public void testCheckRecipientCellMinLength() {
        System.out.println("checkRecipientCell - Minimum Length");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "+2", "Test", "Sent");
        assertEquals(msg.checkRecipientCell(), 1, "Minimum valid recipient should return 1");
    }
    
    // ==================== HASH GENERATION TESTS ====================
    
    @Test(description = "Test createMessageHash format XX:Y:FIRSTLAST")
    public void testCreateMessageHashFormat() {
        System.out.println("createMessageHash - Format");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 0, "+271234567", "Hi thanks", "Sent");
        assertEquals(msg.createMessageHash(), "12:0:HITHANKS", "Hash format should be XX:Y:FIRSTLAST");
    }
    
    @Test(description = "Test hash starts with first two digits")
    public void testCreateMessageHashFirstDigits() {
        System.out.println("createMessageHash - First Digits");
        Quickchatapp_.Message msg = quickChat.new Message("9876543210", 5, "+271234567", "Hello world", "Sent");
        assertTrue(msg.createMessageHash().startsWith("98"), "Hash should start with first 2 digits of ID");
    }
    
    @Test(description = "Test createMessageHash with single word")
    public void testCreateMessageHashSingleWord() {
        System.out.println("createMessageHash - Single Word");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "+271234567", "Hello", "Sent");
        assertEquals(msg.createMessageHash(), "12:1:HELLOHELLO", "Single word should be repeated");
    }
    
    @Test(description = "Test createMessageHash returns uppercase")
    public void testCreateMessageHashUppercase() {
        System.out.println("createMessageHash - Uppercase");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "+271234567", "hello world", "Sent");
        assertEquals(msg.createMessageHash(), "12:1:HELLOWORLD", "Hash should be uppercase");
    }
    
    @Test(description = "Test createMessageHash handles whitespace")
    public void testCreateMessageHashWhitespace() {
        System.out.println("createMessageHash - Whitespace");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "+271234567", "   first   last   ", "Sent");
        assertEquals(msg.createMessageHash(), "12:1:FIRSTLAST", "Should trim and handle whitespace");
    }
    
    @Test(description = "Test createMessageHash with null content")
    public void testCreateMessageHashNullContent() {
        System.out.println("createMessageHash - Null Content");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "+271234567", null, "Sent");
        assertEquals(msg.createMessageHash(), "", "Null content should return empty string");
    }
    
    @Test(description = "Test createMessageHash with empty content")
    public void testCreateMessageHashEmptyContent() {
        System.out.println("createMessageHash - Empty Content");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "+271234567", "", "Sent");
        assertEquals(msg.createMessageHash(), "", "Empty content should return empty string");
    }
    
    @Test(description = "Test createMessageHash with whitespace-only content")
    public void testCreateMessageHashWhitespaceOnly() {
        System.out.println("createMessageHash - Whitespace Only");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "+271234567", "   ", "Sent");
        assertEquals(msg.createMessageHash(), "", "Whitespace-only should return empty string");
    }
    
    @Test(description = "Test createMessageHash with short message ID")
    public void testCreateMessageHashShortID() {
        System.out.println("createMessageHash - Short ID");
        Quickchatapp_.Message msg = quickChat.new Message("1", 1, "+271234567", "Test message", "Sent");
        assertEquals(msg.createMessageHash(), "", "Short ID (< 2 chars) should return empty string");
    }
    
    @Test(description = "Test createMessageHash with multiple spaces between words")
    public void testCreateMessageHashMultipleSpaces() {
        System.out.println("createMessageHash - Multiple Spaces");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 3, "+271234567", "first    middle    last", "Sent");
        assertEquals(msg.createMessageHash(), "12:3:FIRSTLAST", "Should handle multiple spaces correctly");
    }
    
    // ==================== VALIDATION TESTS ====================
    
    @Test(description = "Test validateMessage with valid data")
    public void testValidateMessageValid() {
        System.out.println("validateMessage - Valid");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "+271234567", "This is valid", "Sent");
        assertEquals(msg.validateMessage(), "Message sent", "Valid message should return success");
    }
    
    @Test(description = "Test validateMessage with invalid recipient")
    public void testValidateMessageInvalidRecipient() {
        System.out.println("validateMessage - Invalid Recipient");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "Invalid", "Test", "Sent");
        assertTrue(msg.validateMessage().contains("incorrectly formatted"), 
                   "Invalid recipient should return error message");
    }
    
    @Test(description = "Test validateMessage with null content")
    public void testValidateMessageNullContent() {
        System.out.println("validateMessage - Null Content");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "+271234567", null, "Sent");
        String result = msg.validateMessage();
        assertTrue(result.contains("less than 250"), "Null content should fail validation");
    }
    
    @Test(description = "Test validateMessage with max length (250 chars)")
    public void testValidateMessageMaxLength() {
        System.out.println("validateMessage - Max Length");
        String longMsg = "a".repeat(250);
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "+271234567", longMsg, "Sent");
        assertEquals(msg.validateMessage(), "Message sent", "250 character message should be valid");
    }
    
    @Test(description = "Test validateMessage exceeding max length")
    public void testValidateMessageExceedMaxLength() {
        System.out.println("validateMessage - Exceed Max Length");
        String longMsg = "a".repeat(251);
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "+271234567", longMsg, "Sent");
        assertTrue(msg.validateMessage().contains("less than 250"), 
                   "251+ character message should fail");
    }
    
    @Test(description = "Test validateMessage with empty content")
    public void testValidateMessageEmptyContent() {
        System.out.println("validateMessage - Empty Content");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "+271234567", "", "Sent");
        assertEquals(msg.validateMessage(), "Message sent", "Empty string should pass validation");
    }
    
    @Test(description = "Test validateMessage with recipient missing plus sign")
    public void testValidateMessageNoPlus() {
        System.out.println("validateMessage - No Plus Sign");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "271234567", "Valid content", "Sent");
        assertTrue(msg.validateMessage().contains("incorrectly formatted"),
                   "Recipient without + should fail validation");
    }
    
    @Test(description = "Test validateMessage with valid recipient at boundary")
    public void testValidateMessageBoundaryRecipient() {
        System.out.println("validateMessage - Boundary Recipient");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "+123456789", "Test", "Sent");
        assertEquals(msg.validateMessage(), "Message sent", "10-char recipient should be valid");
    }
    
    // ==================== GETTER TESTS ====================
    
    @Test(description = "Test getMessageID")
    public void testGetMessageID() {
        System.out.println("getMessageID");
        assertEquals(testMessage.getMessageID(), "1234567890", "Should return correct message ID");
    }
    
    @Test(description = "Test getNumMessagesSent")
    public void testGetNumMessagesSent() {
        System.out.println("getNumMessagesSent");
        assertEquals(testMessage.getNumMessagesSent(), 1, "Should return correct number of messages");
    }
    
    @Test(description = "Test getRecipient")
    public void testGetRecipient() {
        System.out.println("getRecipient");
        assertEquals(testMessage.getRecipient(), "+271234567", "Should return correct recipient");
    }
    
    @Test(description = "Test getMessageContent")
    public void testGetMessageContent() {
        System.out.println("getMessageContent");
        assertEquals(testMessage.getMessageContent(), "Hello World", "Should return correct content");
    }
    
    @Test(description = "Test getFlag")
    public void testGetFlag() {
        System.out.println("getFlag");
        assertEquals(testMessage.getFlag(), "Sent", "Should return correct flag/status");
    }
    
    @Test(description = "Test getMessageHash")
    public void testGetMessageHash() {
        System.out.println("getMessageHash");
        assertEquals(testMessage.getMessageHash(), "12:1:HELLOWORLD", "Should return correct hash");
    }
    
    @Test(description = "Test message with Stored flag")
    public void testMessageStoredFlag() {
        System.out.println("Message - Stored Flag");
        Quickchatapp_.Message msg = quickChat.new Message("9876543210", 2, "+271234567", "Test", "Stored");
        assertEquals(msg.getFlag(), "Stored", "Should correctly store Stored flag");
    }
    
    @Test(description = "Test message with Disregard flag")
    public void testMessageDisregardFlag() {
        System.out.println("Message - Disregard Flag");
        Quickchatapp_.Message msg = quickChat.new Message("9876543210", 3, "+271234567", "Test", "Disregard");
        assertEquals(msg.getFlag(), "Disregard", "Should correctly store Disregard flag");
    }
    
    // ==================== EDGE CASE TESTS ====================
    
    @Test(description = "Test message with special characters in content")
    public void testMessageSpecialCharacters() {
        System.out.println("Message - Special Characters");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "+271234567", 
                                                          "Hello! @#$% World?", "Sent");
        assertNotNull(msg.getMessageContent(), "Should handle special characters");
    }
    
    @Test(description = "Test hash with numeric content")
    public void testCreateMessageHashNumericContent() {
        System.out.println("createMessageHash - Numeric Content");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "+271234567", "123 456", "Sent");
        assertEquals(msg.createMessageHash(), "12:1:123456", "Should handle numeric content");
    }
    
    @Test(description = "Test recipient with exactly one digit after plus")
    public void testCheckRecipientCellSingleDigit() {
        System.out.println("checkRecipientCell - Single Digit");
        Quickchatapp_.Message msg = quickChat.new Message("1234567890", 1, "+1", "Test", "Sent");
        assertEquals(msg.checkRecipientCell(), 1, "Single digit after + should be valid");
    }
    
    @Test(description = "Test validation with all valid data")
    public void testValidateMessageComplete() {
        System.out.println("validateMessage - Complete Valid Data");
        Quickchatapp_.Message msg = quickChat.new Message("0987654321", 10, "+27834557", 
                                                          "Did you get the cake?", "Sent");
        assertTrue(msg.checkMessageID(), "ID should be valid");
        assertEquals(msg.checkRecipientCell(), 1, "Recipient should be valid");
        assertEquals(msg.validateMessage(), "Message sent", "Complete message should be valid");
        assertEquals(msg.createMessageHash(), "09:10:DIDCAKE?", "Hash should be correct");
    }
}