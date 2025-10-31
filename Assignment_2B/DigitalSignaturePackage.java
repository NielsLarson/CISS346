/*
 * Name: Ella Moshay and Niels Larson
 * Date: 10/25/2025
 * Description: Assignment 02 Part A
 */

import java.security.PublicKey;
import java.util.Base64;

public class DigitalSignaturePackage 
{
    private static final String DIGITAL_SIGNATURE_PACKAGE_COMPONENT_SEPERATOR =  "<DIGITAL_SIGNATURE_PACKAGE_COMPONENT_SEPERATOR>";
	private static final String DIGITAL_CERTIFICATE_COMPONENT_SEPERATOR =  "<DIGITAL_CERTIFICATE_COMPONENT_SEPERATOR>";
	
	private static final int PACKAGE_MESSAGE_INDEX = 0;
    private static final int PACKAGE_DIGITAL_SIGNATURE_INDEX = 1;
	private static final int PACKAGE_CERTIFICATE_INDEX = 2;
	private static final int DIGITAL_CERTIFICATE_COMPANY_NAME_INDEX = 0;
	private static final int DIGITAL_CERTIFICATE_COMPANY_DOMAIN_NAME_INDEX = 1;
	private static final int DIGITAL_CERTIFICATE_COMPANY_EMAIL_INDEX = 2;
	private static final int DIGITAL_CERTIFICATE_PUBLIC_KEY_INDEX = 3;
	
	
	public static String createPackage(String message, byte[] digitalSignature,  DigitalCertificate digitalCertificate) throws Exception
    {
		//Converting digital signature and digital certificate to string
		String digitalSignatureAsString = Base64.getEncoder().encodeToString(digitalSignature);
		String certificate = digitalCertificate.getDigitalCertificateAsString();
		StringBuilder stringBuilder = new StringBuilder();

		//Building the digital signature package in a string
		stringBuilder.append(message);
		stringBuilder.append(DIGITAL_SIGNATURE_PACKAGE_COMPONENT_SEPERATOR);
		stringBuilder.append(digitalSignatureAsString);
		stringBuilder.append(DIGITAL_SIGNATURE_PACKAGE_COMPONENT_SEPERATOR);
		stringBuilder.append(certificate);
		String digitalSignaturePackage = stringBuilder.toString();
        
		return digitalSignaturePackage; 
	} 

	public static boolean verifyPackage(String digitalSignaturePackage) throws Exception 
	{
		//Extracting package components from digital signature package
		String[] digitalSignaturePackageComponents = extractPackageComponents(digitalSignaturePackage); 
		String message = digitalSignaturePackageComponents[PACKAGE_MESSAGE_INDEX];
		String digitalSignatureAsString = digitalSignaturePackageComponents[PACKAGE_DIGITAL_SIGNATURE_INDEX];
		String digitalCerificate = digitalSignaturePackageComponents[PACKAGE_CERTIFICATE_INDEX];
        
		//Extracting public key from digital certificate
		String [] digitalCertificateComponents = digitalCerificate.split(DIGITAL_CERTIFICATE_COMPONENT_SEPERATOR);
		byte[] messageAsBytes = message.getBytes();
		byte[] digitalSignatureAsBytes = Base64.getDecoder().decode(digitalSignatureAsString.getBytes("UTF-8"));
		String digitalCertificatePublicKey = digitalCertificateComponents[DIGITAL_CERTIFICATE_PUBLIC_KEY_INDEX]
			.replaceAll("\\s+", "")
			.replaceAll("[^A-Za-z0-9+/=]", "")
			.trim();
		PublicKey publicKey = RsaEncryptor.getPublicKeyFromBase64String(digitalCertificatePublicKey);

		//Verifying public key
		boolean result = DigitalSignature.verify(messageAsBytes, digitalSignatureAsBytes, publicKey);

		return result;
	}

	public static void outputPackageComponents(String digitalSignaturePackage) throws Exception
	{
		String[] digitalSignaturePackageComponents = extractPackageComponents(digitalSignaturePackage); 

		String message = digitalSignaturePackageComponents[PACKAGE_MESSAGE_INDEX];
		String digitalSignatureAsString = digitalSignaturePackageComponents[PACKAGE_DIGITAL_SIGNATURE_INDEX];
		String digitalCertificate = digitalSignaturePackageComponents[PACKAGE_CERTIFICATE_INDEX];

		String[] digitalCertificateComponents = digitalCertificate.split(DIGITAL_CERTIFICATE_COMPONENT_SEPERATOR);
		String digitalCertificateCompanyName = digitalCertificateComponents[DIGITAL_CERTIFICATE_COMPANY_NAME_INDEX];
		String digitalCertificateCompanyDomainName = digitalCertificateComponents[DIGITAL_CERTIFICATE_COMPANY_DOMAIN_NAME_INDEX];
		String digitalCertificateCompanyEmail = digitalCertificateComponents[DIGITAL_CERTIFICATE_COMPANY_EMAIL_INDEX];
		String digitalCertificatePublicKey = digitalCertificateComponents[DIGITAL_CERTIFICATE_PUBLIC_KEY_INDEX];

		System.out.println();
        System.out.println("Package Message:\n\n" + message);
        System.out.println();
        System.out.println("Signed Message:\n\n" + digitalSignatureAsString);
        System.out.println();
        System.out.println("Digital Certificate: Company Name: " + digitalCertificateCompanyName);
        System.out.println();
		System.out.println("Digital Certificate: Company Domain Name: " + digitalCertificateCompanyDomainName);
        System.out.println();
		System.out.println("Digital Certificate: Company Email: " + digitalCertificateCompanyEmail);
        System.out.println();
		System.out.println("Digital Certificate: Public Key:\n\n" + digitalCertificatePublicKey);
        System.out.println();
	} 

	private static String[] extractPackageComponents(String digitalSignaturePackage) throws Exception 
	{ 
		String[] digitalSignaturePackageComponents = digitalSignaturePackage.split(DIGITAL_SIGNATURE_PACKAGE_COMPONENT_SEPERATOR);
        
		return digitalSignaturePackageComponents; 
	} 
}

