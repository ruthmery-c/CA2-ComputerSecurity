import javax.crypto.KeyGenerator;
import java.io.File;
import java.io.IOException;
import java.util.InputMismatchException;
import java.io.FileNotFoundException;
import java.util.Locale;
import java.util.Scanner;

public class AES_Encryption {
    public static void main(String[] args) {
        Scanner keyboard = new Scanner(System.in);
        int choice = 0;
        System.out.println("Welcome to the AES encryption program.\n");
        do {
            try {
                System.out.println("Please select one of the following options:");
                System.out.println("1. Encrypt file\t2. Decrypt file\t3. Exit menu");
                choice = keyboard.nextInt();
                keyboard.nextLine();
                if (choice == 1) {
                   String filename = requestFilename(keyboard);
                   if(filename.equalsIgnoreCase("exit")){
                       System.out.println("⬅ ⬅ ⬅ Returning to Main Menu");
                       System.out.println();
                       choice = 0;
                   }

                } else if (choice == 2) {
                    System.out.println("Decryption mode initiated");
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
            } catch (InputMismatchException e) {//needs to clean scanner because occurs before the Scanner successfully reads it asi que el valor se queda "flotandop" o voland osin salir
                //InputMismatch is for handleng whatever that is not an integer like letters
                System.out.println("Error occurred. Please enter a valid menu option"); //el menu principal necesito InputMismatchException y IllegalArgumentException uno para controlar cosas como letras y decimal, el otro para rechazar los int que estaban fuera de 1 y 3
                keyboard.nextLine();
            }
        }
        while (choice != 3);
    }

    //Getting filename
    public static String requestFilename(Scanner keyboard) {
        String filename="";
        boolean submenu = true;

        System.out.println("----Encryption mode initiated----");
        /*// link File object with a file on disk
                        File inputFile = new File(filename);
                        //link Scanner object with the File
                        Scanner input = new Scanner(inputFile);*/
            do {
                try {
                    System.out.println("Please enter the file name or type EXIT to go back to main menu:");
                    filename = keyboard.nextLine();
                    if(filename.equalsIgnoreCase("exit")){
                        submenu = false;
                    }else if(filename.isBlank()){
                        throw new IllegalArgumentException("Filename cannot be blank ✖"); //a blank is not an erorr for JAVA so exeption is handled manually
                    }else{
                        // link File object with a file on disk
                        File inputFile = new File(filename);
                        if(!inputFile.exists()){
                            throw new IllegalArgumentException("Sorry, this file does not exist.");
                        }else{
                            System.out.println("File was found!");
                            submenu = false;
                        }
                    }
                }catch(IllegalArgumentException e){ //exception for blank
                    System.out.println(e.getMessage());
                }
            }while(submenu);
        return filename;
    }


    //public static void encryptFile(String name) {}



    /*Methods
     *
     * public static String decryptFile(){}
     * public static String requestFilename(){}
     * public static String generateKey(){}
     * */


}
