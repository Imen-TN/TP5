// corbaServer/BanqueServer.java

package corbaServer;

import org.omg.CORBA.ORB;
import org.omg.CosNaming.NameComponent;
import org.omg.CosNaming.NamingContextExt;
import org.omg.CosNaming.NamingContextExtHelper;
import org.omg.PortableServer.POA;
import org.omg.PortableServer.POAHelper;
import service.BanqueImpl;

import javax.naming.Context;
import javax.naming.InitialContext;
import java.util.Properties;

public class BanqueServer {
    public static void main(String[] args) {
        try {
            // 1. Initialize the ORB (Object Request Broker)
            // The properties will be loaded from jndi.properties file
            Properties properties = new Properties();
            properties.put("java.naming.factory.initial", "com.sun.jndi.cosnaming.CNCtxFactory");
            properties.put("java.naming.provider.url", "iiop://localhost:900");
            ORB orb = ORB.init(args, properties);

            // 2. Get reference to RootPOA & activate the POAManager
            POA rootpoa = POAHelper.narrow(orb.resolve_initial_references("RootPOA"));
            rootpoa.the_POAManager().activate();

            // 3. Create the servant (the implementation of our service)
            BanqueImpl banqueImpl = new BanqueImpl();

            // 4. Get object reference from the servant
            org.omg.CORBA.Object ref = rootpoa.servant_to_reference(banqueImpl);

            // 5. Use JNDI to register the object with the Naming Service
            Context ctx = new InitialContext(properties);
            ctx.rebind("Banque", ref);

            System.out.println("Server is running and waiting for client requests...");

            // 6. Wait for invocations from clients
            orb.run();

        } catch (Exception e) {
            System.err.println("ERROR: " + e);
            e.printStackTrace(System.out);
        }

        System.out.println("Server Exiting...");
    }
}