package ContoCorrente;


public class ContoCorrente {
	
	//ATTRIBUTI
	public String IBAN;
	Persona Intestatario;
	public double Saldo;
	
	// COSTRUTTORI
	
	public ContoCorrente() {};
	public ContoCorrente(String IBAN, Persona Intestatario) {
		this.IBAN = IBAN;
		this.Intestatario= Intestatario;

		Saldo = 0.0;
		
		Intestatario.aggiungiContoCorrente(this);
	}
	
		
	//METODI
	public void Versa(double ImportoDaVersare) throws VersamentoErratoException{  //min 0, max 1000
		if (ImportoDaVersare<0 || ImportoDaVersare>1000)
		{
			System.out.println("Importo Errato, versamento fallito");
			throw new VersamentoErratoException();
		}
		else
		{
			Saldo = Saldo + ImportoDaVersare;
			System.out.println("Importo Valido, il Conto "+IBAN+" di "+Intestatario.Cognome+" ora ha saldo: "+Saldo);
			return ;
		}
		
	}
	
	
	public boolean Preleva(double ImportoDaPrelevare){ //min 0, max 250
		if(ImportoDaPrelevare<0||ImportoDaPrelevare>250||ImportoDaPrelevare>Saldo)
			return false;
		else
		{
			Saldo = Saldo -ImportoDaPrelevare;
			return true;
		}
	}
	
	public double getSaldo() {
        return Saldo;
    }
	
	
	
	
	@Override
	 public String toString() {
	        return "Numero conto: " + IBAN + ", Saldo: " + String.format("%.2f", Saldo) + "€";
	    }
	 
	 
}

