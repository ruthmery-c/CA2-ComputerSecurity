import javax.crypto.*;
import java.util.Base64;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.security.InvalidKeyException;
import java.util.InputMismatchException;
import java.util.Scanner;
import javax.crypto.spec.GCMParameterSpec;
import java.security.InvalidAlgorithmParameterException;

public class AES_Encryption {
    public static void main(String[] args) {
        Scanner keyboard = new Scanner(System.in);
        int choice = 0;
        System.out.println("Welcome to the AES encryption program.\n");
        do {
            try {
                System.out.println("Please select one of the following options:");
                System.out.println("1. Encrypt file\t\t2. Decrypt file\t\t3. Exit menu");
                choice = keyboard.nextInt();
                keyboard.nextLine();
                if (choice == 1) {
                    String filename = requestFilename(keyboard);
                    if (filename.equalsIgnoreCase("exit")) {
                        System.out.println("⬅ ⬅ ⬅ Returning to Main Menu");
                        System.out.println();
                        choice = 0;
                    } else {
                        //System.out.println("Here's your encryption key:");
                        System.out.println("----Encryption mode initiated----");
                        System.out.println("Preparing \"" + filename + "\" for AES encryption...");
                        System.out.println();
                        encryptFile(filename);
                    }
                } else if (choice == 2) {
                    String filename = requestFilename(keyboard);
                    if (filename.equalsIgnoreCase("exit")) {
                        System.out.println("⬅ ⬅ ⬅ Returning to Main Menu");
                        System.out.println();
                        choice = 0;
                    } else {
                        System.out.println("----Decryption mode initiated----");
                        System.out.println("Preparing \"" + filename + "\" for AES decryption...");
                        System.out.println();
                        boolean submenu = true;

                        do {
                            String userKey = requestKey(keyboard);

                            if (userKey.equalsIgnoreCase("exit")) {
                                System.out.println("⬅ ⬅ ⬅ Returning to Main Menu");
                                submenu = false;
                            } else {
                                    decryptFile(filename, userKey);
                                    submenu = false;
                            }
                        } while (submenu);
                    }
                } else if (choice == 3) {
                    System.out.println("Exiting menu...");
                    System.out.println();
                    System.out.println("Thanks for giving this project 100%!");
                    System.out.println("Goodbye!");
                } else {
                    throw new IllegalArgumentException("Invalid option"); //Menu options 1 to 5: Error handling for integers but that aren't menu options
                }
            } catch (IllegalArgumentException e) {//doesn't need to clean the scanner because the value has been read
                //Menu options 1 to 5: Error handling for integers but that aren't menu options. Message created inside the menu if else statement
                System.out.println(e.getMessage());
            } catch (
                    InputMismatchException e) {//needs to clean scanner because occurs before the Scanner successfully reads it asi que el valor se queda "flotandop" o voland osin salir
                //InputMismatch is for handleng whatever that is not an integer like letters
                System.out.println("Error occurred. Please enter a valid menu option"); //el menu principal necesito InputMismatchException y IllegalArgumentException uno para controlar cosas como letras y decimal, el otro para rechazar los int que estaban fuera de 1 y 3
                keyboard.nextLine();
            }
        }
        while (choice != 3);
    }

    //Getting and verifying filename
    public static String requestFilename(Scanner keyboard) {
        String filename = "";
        boolean submenu = true;
        do {
            try {
                System.out.println("Please enter the file name or type EXIT to go back to main menu:");
                filename = keyboard.nextLine();
                if (filename.equalsIgnoreCase("exit")) {
                    submenu = false;
                } else if (filename.isBlank()) {
                    throw new IllegalArgumentException("Filename cannot be blank ✖"); //a blank is not an erorr for JAVA so exeption is handled manually
                } else {
                    // link File object with a file on disk
                    File inputFile = new File(filename);
                    if (!inputFile.exists()) { //saying if file doesn't exist then throw exeption BUT not getting out of the loop
                        throw new IllegalArgumentException("Sorry, this file does not exist.");
                    } else {
                        System.out.println("File was found!");
                        System.out.println();
                        submenu = false;
                    }
                }
            } catch (IllegalArgumentException e) { //exception for blank
                System.out.println(e.getMessage());
            }
        } while (submenu);
        return filename;
    }

    //Encrypting file
    public static void encryptFile(String name) {
        try {
            // 1. Generating random key
            KeyGenerator generator = KeyGenerator.getInstance("AES"); //gets a key designed for AES 1.1
            generator.init(256); //Key size of 256 bits 1.2
            SecretKey key = generator.generateKey(); //actual random key 1.3

            /*To display a legible key is necessary to use Base64*/
            // 2. Convert the key into readable text using Base64
            String readableKey = Base64.getEncoder().encodeToString(key.getEncoded());

            // 3. Read the original file so stores its contents in bytes
            byte[] data = Files.readAllBytes(Path.of(name));
            //System.out.println("Bytes read: " + data.length);

            // 4. Create the Cipher and initialize it for encryption
            //Important: this step lets Java now HOW to encrypt the data (but it's not executing anything yet)
            Cipher cipherMachine = Cipher.getInstance("AES/GCM/NoPadding"); //The class Cipher is what can actually perform the encryption
            cipherMachine.init(Cipher.ENCRYPT_MODE, key);

            // 5. Retrieve the Initialization Vector (IV). This is to avoid generating the same cipher text if we encrypt it again using the exact same key
            byte[] iv = cipherMachine.getIV(); //the exact sale one is needed when decrypting. It's similar than salt now in the variablee iv
            //System.out.println("IV size: " + iv.length);

            // 6. Encrypt the original file contents (Encryption finally happening)
            byte[] encryptedData = cipherMachine.doFinal(data);

            // 7. Save the encrypted data and IV into a new file
            //Preparing the information
            String readableEncrypt = Base64.getEncoder().encodeToString(encryptedData); //converts the message into Base64 and saves it into a variable
            String readableIV = Base64.getEncoder().encodeToString(iv); // converts the IV into Base64 and saves it into a variable
            String fileContentEncrypted = readableIV + "\n" + readableEncrypt;
            //How to find the file destination
            String encryptedFilename = name + ".enc"; // name into a String variable
            Path outputPath = Path.of(encryptedFilename); //to find where the destination is located
            //Writing into a file
            Files.writeString(outputPath, fileContentEncrypted);

            // 8. Display the key and successful encryption message
            System.out.println(".\n.\n.");
            System.out.println("File successfully encrypted!");
            System.out.println("Encrypted file: " + encryptedFilename);
            System.out.println();
            System.out.println("⬇︎⬇︎⬇︎");
            System.out.println("Here is your encryption key: " + readableKey);
            System.out.println();

        } catch (NoSuchAlgorithmException e) {
            System.out.println("Error, encryption algorithm unavailable.");
        } catch (IOException e) { //File is read here (in bytes) byte [] data = Files.readAllBytes(Path.of(name));
            System.out.println("Error reading or writing the file");
        } catch (InvalidKeyException e) {
            System.out.println("Error, you used an invalid key");
        } catch (NoSuchPaddingException e) {
            System.out.println("Error, encryption padding unavailable.");
        } catch (IllegalBlockSizeException e) {
            System.out.println("Error, encryption block size unavailable.");
        } catch (BadPaddingException e) {
            System.out.println("Error, encryption padding unavailable.");
        }

    }

    public static String requestKey(Scanner keyboard) {
        String inputKey = "";
        boolean submenu = true;
        do {
            try {
                System.out.println("Please enter the your secret key or type EXIT to go back to main menu:");
                inputKey = keyboard.nextLine();
                if (inputKey.equalsIgnoreCase("exit")) {
                    submenu = false;
                } else if (inputKey.isBlank()) {
                    throw new IllegalArgumentException("The key cannot be blank ✖"); //a blank is not an erorr for JAVA so exeption is handled manually
                } else {
                    // convert key
                    byte[] keyBytes = Base64.getDecoder().decode(inputKey); // This just convert a key back to bytes but doesn't check if it's the right key
                    submenu = false;
                }
            } catch (IllegalArgumentException e) { //exception for blank
                System.out.println(e.getMessage());
            }
        } while (submenu);
        return inputKey;
    }

    //Decrypting file
    public static void decryptFile(String name, String key) {
        try {
            // 1. Recover the original AES key
            byte[] userKey = Base64.getDecoder().decode(key); // key that the user gave
            SecretKey originalKey = new SecretKeySpec(userKey, "AES"); //converts the bytes

            // 2. Read the encrypted file
            String fileContent = Files.readString(Path.of(name));
            String[] parts = fileContent.split("\n");
            if (parts.length != 2) {
                System.out.println("Invalid encrypted file."); //making sure a file has the 2 lines when encrypted
                return;
            }

            // 3. Recover by reversing the encryption data
            byte[] iv = Base64.getDecoder().decode(parts[0]); //iv is in the first line
            byte[] encryptedData = Base64.getDecoder().decode(parts[1]); //the actual message is in the second line

            // 4. Create and initialise the Cipher
            Cipher cipherMachine = Cipher.getInstance("AES/GCM/NoPadding");
            cipherMachine.init(Cipher.DECRYPT_MODE, originalKey, new GCMParameterSpec(128, iv));  //Needs GCMP so the iv is accepted

            // 5. Decrypt the file
            byte[] decryptedData = cipherMachine.doFinal(encryptedData);

            // 6. Save the decrypted file
            String decryptedFilename =  name + ".dec";
            Path outputPath = Path.of(decryptedFilename);
            Files.write(outputPath, decryptedData);

            // 7. Display successful decryption message
            System.out.println(".\n.\n.");
            System.out.println("File successfully decrypted!");
            System.out.println("Decrypted file: " + decryptedFilename);

        } catch (NoSuchAlgorithmException e) {
            System.out.println("Error, decryption algorithm unavailable.");
        } catch (IOException e) {
            System.out.println("Error reading or writing the file.");
        } catch (InvalidKeyException e) {
            System.out.println("Error, you used an invalid key.");
        } catch (NoSuchPaddingException e) {
            System.out.println("Error, decryption padding unavailable.");
        } catch (IllegalBlockSizeException e) {
            System.out.println("Error, invalid decryption block size.");
        } catch (BadPaddingException e) {
            System.out.println("Error, incorrect key or damaged file.");
        } catch (InvalidAlgorithmParameterException e) {
            System.out.println("Error, invalid IV.");
        }
    }


}
