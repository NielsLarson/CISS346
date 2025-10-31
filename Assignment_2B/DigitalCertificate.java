import java.security.PublicKey;

public class DigitalCertificate 
{
    String companyName;
    String companyDomainName;
    String companyEmail;
    PublicKey publicKey;

    private static final String DIGITAL_CERTIFICATE_COMPONENT_SEPERATOR =  "<DIGITAL_CERTIFICATE_COMPONENT_SEPERATOR>";

    public DigitalCertificate(String companyName, String comanyDomainName, String companyEmail, PublicKey publicKey)
    {
        this.companyName = companyName;
        this.companyDomainName = comanyDomainName;
        this.companyEmail = companyEmail;
        this.publicKey = publicKey;
    }

    public String getDigitalCertificateAsString() throws Exception
    {
        String publicKeyAsString = RsaEncryptor.getPublicKeyAsBase64String(publicKey);

        StringBuilder stringBuilder = new StringBuilder();

        stringBuilder.append(companyName);
        stringBuilder.append(DIGITAL_CERTIFICATE_COMPONENT_SEPERATOR);
        stringBuilder.append(companyDomainName);
        stringBuilder.append(DIGITAL_CERTIFICATE_COMPONENT_SEPERATOR);
        stringBuilder.append(companyEmail);
        stringBuilder.append(DIGITAL_CERTIFICATE_COMPONENT_SEPERATOR);
        stringBuilder.append(publicKeyAsString);

        String digitalCertificateAsString = stringBuilder.toString();

        return digitalCertificateAsString;
    }
}
