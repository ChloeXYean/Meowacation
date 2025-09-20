import java.util.Scanner;

public class TransactionHistory {
    TransactionController tc = new TransactionController();
    Scanner sc = new Scanner(System.in);
    String CustomerId;

    public TransactionHistory(){
        CustomerId="";
    }


    public void displayTransactionHistory(){ 
        ReceiptionistMainMenu.clearScreen();




        while(true){
            ReceiptionistMainMenu.clearScreen();
            System.out.println("====================================");
            System.out.println("||          TRANSACTION           ||");
            System.out.println("====================================");            
            System.out.print("\nEnter a Customer ID: ");
            CustomerId=sc.nextLine();

            tc.displayTransactionsByCustomerId(CustomerId);

            boolean quitLoop = true;
            while (quitLoop) {
                System.out.print("Do you want to search for another Customer ID? (1 - Yes | 0 - No):  ");
                String answer = sc.nextLine();
        
                if (answer.equals("1")) {

                    quitLoop = false; 
                } else if (answer.equals("0")) {
                    quitLoop = false; 
                    ReceiptionistMainMenu.clearScreen();
                    System.out.println("\n[Returning to Main Menu...]\n");
                    quitLoop = false; 
                    ReceiptionistMainMenu.main(null);
                } else {
                    System.out.println("ERROR: Please enter 1 to continue or 0 to return to the main menu.\n");
                }
            }
        
    }
}
}