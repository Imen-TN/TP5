// corbaClient/BanqueClient.java

package corbaClient;

import corbaBanque.Compte;
import corbaBanque.IBanqueRemote;
import corbaBanque.IBanqueRemoteHelper;
import org.omg.CORBA.ORB;
import org.omg.CosNaming.NamingContextExt;
import org.omg.CosNaming.NamingContextExtHelper;

import javax.naming.Context;
import javax.naming.InitialContext;
import java.util.Properties;

public class BanqueClient {
    public static void main(String[] args) {
        try {
            // 1. Set up properties for JNDI to find the Naming Service
            Properties properties = new Properties();
            properties.put("java.naming.factory.initial", "com.sun.jndi.cosnaming.CNCtxFactory");
            properties.put("java.naming.provider.url", "iiop://localhost:900");

            // 2. Get the initial naming context
            Context ctx = new InitialContext(properties);

            // 3. Look up the remote object's reference from the Naming Service
            Object ref = ctx.lookup("Banque");

            // 4. Cast (narrow) the generic CORBA object to our specific interface type
            IBanqueRemote stub = IBanqueRemoteHelper.narrow((org.omg.CORBA.Object) ref);

            // --- Now we can call the remote methods via the stub ---

            System.out.println("--- Testing the remote banking service ---");

            // a. Create a new account
            System.out.println("\n1. Creating a new account with initial balance 1000...");
            Compte newAccount = new Compte(0, 1000.0f); // Code is set by server
            Compte createdAccount = stub.creerCompte(newAccount);
            System.out.println(" -> Account created with code: " + createdAccount.code + " and balance: " + createdAccount.solde);

            long accountCode = createdAccount.code;

            // b. Deposit money
            System.out.println("\n2. Depositing 500 into account " + accountCode + "...");
            stub.verser(500.0f, accountCode);
            System.out.println(" -> Deposit successful.");

            // c. Get account details
            System.out.println("\n3. Checking balance of account " + accountCode + "...");
            Compte updatedAccount = stub.getCompte(accountCode);
            System.out.println(" -> Current balance: " + updatedAccount.solde);

            // d. Withdraw money
            System.out.println("\n4. Withdrawing 200 from account " + accountCode + "...");
            stub.retirer(200.0f, accountCode);
            System.out.println(" -> Withdrawal successful.");
            updatedAccount = stub.getCompte(accountCode);
            System.out.println(" -> New balance: " + updatedAccount.solde);


            // e. Get all accounts
            System.out.println("\n5. Getting list of all accounts...");
            Compte[] allAccounts = stub.getComptes();
            for (Compte compte : allAccounts) {
                System.out.println(" -> Account Code: " + compte.code + ", Balance: " + compte.solde);
            }

            // f. Convert amount
            System.out.println("\n6. Converting 150 EUR to TND...");
            double convertedAmount = stub.conversion(150.0f);
            System.out.println(" -> 150 EUR is equal to " + convertedAmount + " TND.");


        } catch (Exception e) {
            System.err.println("Client exception: " + e);
            e.printStackTrace(System.out);
        }
    }
}