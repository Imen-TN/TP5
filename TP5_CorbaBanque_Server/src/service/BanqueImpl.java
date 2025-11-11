// service/BanqueImpl.java

package service;

import corbaBanque.Compte;
import corbaBanque.IBanqueRemotePOA;

import java.util.ArrayList;
import java.util.List;

// The servant class that implements the remote interface logic.
// It must extend the generated POA skeleton class.
public class BanqueImpl extends IBanqueRemotePOA {

    // Use a List to store the bank accounts in memory.
    private List<Compte> comptes = new ArrayList<>();
    private long nextCode = 1; // Simple way to generate unique account codes.

    @Override
    public Compte creerCompte(Compte cpte) {
        // Assign a new unique code and add the account to the list.
        cpte.code = nextCode++;
        comptes.add(cpte);
        System.out.println("New account created: Code=" + cpte.code + ", Initial Balance=" + cpte.solde);
        return cpte;
    }

    @Override
    public void verser(float mt, long code) {
        Compte cpte = getCompteByCode(code);
        if (cpte != null) {
            cpte.solde += mt;
            System.out.println("Deposit of " + mt + " to account " + code + ". New balance: " + cpte.solde);
        } else {
            System.out.println("Deposit failed: Account " + code + " not found.");
        }
    }

    @Override
    public void retirer(float mt, long code) {
        Compte cpte = getCompteByCode(code);
        if (cpte != null) {
            if (cpte.solde >= mt) {
                cpte.solde -= mt;
                System.out.println("Withdrawal of " + mt + " from account " + code + ". New balance: " + cpte.solde);
            } else {
                System.out.println("Withdrawal failed: Insufficient funds for account " + code);
            }
        } else {
            System.out.println("Withdrawal failed: Account " + code + " not found.");
        }
    }

    @Override
    public Compte getCompte(long code) {
        Compte cpte = getCompteByCode(code);
        if (cpte != null) {
            System.out.println("Fetching account: " + code);
        } else {
            System.out.println("Fetch failed: Account " + code + " not found.");
        }
        return cpte;
    }

    @Override
    public Compte[] getComptes() {
        System.out.println("Fetching all accounts.");
        // Convert the List to an array to match the IDL definition.
        return comptes.toArray(new Compte[0]);
    }

    @Override
    public double conversion(float mt) {
        // Assuming a fixed conversion rate, e.g., 1 EUR = 3.4 TND
        double convertedAmount = mt * 3.4;
        System.out.println("Converting " + mt + " EUR to TND. Result: " + convertedAmount);
        return convertedAmount;
    }

    // Helper method to find an account by its code.
    private Compte getCompteByCode(long code) {
        for (Compte c : comptes) {
            if (c.code == code) {
                return c;
            }
        }
        return null; // A null account is fine in CORBA to indicate "not found".
    }
}