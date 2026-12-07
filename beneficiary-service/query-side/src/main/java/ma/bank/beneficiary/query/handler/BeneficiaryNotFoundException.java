package ma.bank.beneficiary.query.handler;

public class BeneficiaryNotFoundException extends RuntimeException {
    public BeneficiaryNotFoundException(String id) { super("Bénéficiaire introuvable : " + id); }
}
