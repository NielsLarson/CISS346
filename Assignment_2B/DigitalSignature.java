import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.util.Base64;

public class DigitalSignature 
{
    //The SHA256 RSA signature algorithm uses the SHA256 data digest with the 
    //RSASSA-PKCS1-v1_5 signature scheme as defined in PKCS #1 v2.2.
	private static final String SIGNING_ALGORITHM = "SHA256withRSA"; 
	
	public static byte[] create(byte[] message, PrivateKey privateKey) throws Exception 
	{ 
		Signature signature = Signature.getInstance(SIGNING_ALGORITHM); 
		signature.initSign(privateKey); 
		signature.update(message); 

        byte[] signatureAsBytes = signature.sign();

        return signatureAsBytes; 
	} 

	public static byte[] create(String message, PrivateKey privateKey) throws Exception 
	{ 
		byte[] messageAsBytes = message.getBytes();

        byte[] signatureAsBytes = create(messageAsBytes, privateKey);

        return signatureAsBytes; 
	} 

	public static boolean verify(byte[] message, byte[] signatureToVerify, PublicKey publicKey) throws Exception 
	{ 
		Signature signature = Signature.getInstance(SIGNING_ALGORITHM); 
		signature.initVerify(publicKey); 
		signature.update(message); 
		
        boolean result = signature.verify(signatureToVerify);

        return result; 
	} 

    public static boolean verify(String message, String signatureToVerify, PublicKey publicKey) throws Exception 
	{ 
        byte[] messageAsBytes = message.getBytes();

		byte[] digitalSignatureAsBytes = signatureToVerify.getBytes("UTF-8");
		byte[] digitalSignature = Base64.getDecoder().decode(digitalSignatureAsBytes);

        boolean result = verify(messageAsBytes, digitalSignature, publicKey);

        return result; 
	} 

	static void writeMessageToFile(String message, String filename) throws Exception
    {
        FileWriter fileWriter = new FileWriter(filename, false);

        fileWriter.write(message);
        
        fileWriter.close();
    }

    static String readMessageFromFile(String filename) throws Exception
    {
        StringBuilder stringBuilder = new StringBuilder();

        FileReader fileReader = new FileReader(filename);

        BufferedReader bufferedReader = new BufferedReader(fileReader);

        String fileline = bufferedReader.readLine();

        while (fileline != null)
        {
            stringBuilder.append(fileline + "\n");

            fileline = bufferedReader.readLine();
        }

        bufferedReader.close();

        return stringBuilder.toString();
    }
}
