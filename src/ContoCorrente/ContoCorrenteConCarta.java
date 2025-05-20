package ContoCorrente;
//LA PAROLA EXTENDS SIGNFICA CHE NON SI PARTE DA ZERO PERCHè SI PORTA IL CODICE DI CONTOCORRENTE E AGGIUNGUAMO CIò CHE NON è PRESENTE 
public class ContoCorrenteConCarta extends ContoCorrente
{
	//ATTRIBUTI
	public String NumeroCarta;
	public double SaldoMensile=1500;

	public ContoCorrenteConCarta(String newIBAN, Persona newIntestatario, String NumeroCarta) 
	{
		
		//super(newIBAN, newIntestatario, newSaldo); //richiamo il costruttore della superclasse
		super( newIBAN, newIntestatario); //richiamo il costruttore della superclasse
		this.NumeroCarta = NumeroCarta;
	}
	
	//METODI
	public void aggiungiSpesa(double spesa) 
	{
		
		if (spesa>0)
		{
			SaldoMensile -= spesa;
		}
	}
	
	

	
	 @Override
	public boolean Preleva(double ImportoDaPrelevare) {
		// TODO Auto-generated method stub
		return super.Preleva(ImportoDaPrelevare);
	}

	public String toString() {
	        return "Numero conto: " + IBAN + ", Saldo: " + String.format("%.2f", Saldo) + "€, il saldo mensile è "  +SaldoMensile+" € , con carta numero " +NumeroCarta;
	    }

}
