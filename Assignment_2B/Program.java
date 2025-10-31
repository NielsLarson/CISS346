import java.security.PrivateKey; 
import java.security.PublicKey; 

public class Program 
{ 
    private static final String COMPANY_NAME = "Never Crash Software Services";
    private static final String COMPANY_DOMAIN_NAME = "NCSS.com";
    private static final String COMPANY_EMAIL = "support@ncss.com";
    private static final String MESSAGE_FILENAME = "Message.txt"; 
    private static String publicKeyFilename = "public.key";
    private static String privateKeyFilename = "private.key";

	public static void main(String args[]) throws Exception 
	{
        //Generate public-private key pair
        RsaEncryptor.createPublicPrivateKeyPair(publicKeyFilename, privateKeyFilename, RsaEncryptor.SAVED_KEY_AS_BASE_64_STRING_TO_TEXT_FILE);

        //Read public key from file
        PublicKey publicKey = RsaEncryptor.readPublicKeyFromBase64TextFile(publicKeyFilename);

        //Read private key from file
        PrivateKey privateKey = RsaEncryptor.readPrivateKeyFromBase64TextFile(privateKeyFilename);

        //Create Digital Certificate
        DigitalCertificate digitalCertificate = new DigitalCertificate(COMPANY_NAME, COMPANY_DOMAIN_NAME, COMPANY_EMAIL, publicKey);
        
        //Message to sign
        String message = DigitalSignature.readMessageFromFile(MESSAGE_FILENAME);
        byte[] messageAsBytes = message.getBytes();

		//Create digital signature 
        byte[] signature = DigitalSignature.create(messageAsBytes, privateKey); 
        
        //Create the package
        String digitalSignaturePackage = DigitalSignaturePackage.createPackage(message, signature, digitalCertificate);

        //Output the package
        DigitalSignaturePackage.outputPackageComponents(digitalSignaturePackage);

        //Verify package
        boolean result =  DigitalSignaturePackage.verifyPackage(digitalSignaturePackage);
		System.out.println("Digital signature is valid: " + result);
	} 
} 
