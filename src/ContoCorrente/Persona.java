package ContoCorrente;
import java.util.*;

public class Persona {
	
	//ATTRIBUTI
	String Nome;
	String Cognome;
	String CodiceFiscale;
	String CAP;
	//ContoCorrente[] ElencoConti;
	
	ArrayList<ContoCorrente> ElencoConti;
	
	
	//COSTUTTORI
	public Persona(String newNome, String newCognome, String newCF, String newCAP) {
		Nome = newNome;
		Cognome = newCognome;
		CodiceFiscale = newCF;
		CAP = newCAP;
		ElencoConti = new ArrayList<ContoCorrente>();
 	}

	
	public void aggiungiContoCorrente(ContoCorrente newConto) {
//		for(int i=0; i<ElencoConti.length; i++) 
//		{
//			if(ElencoConti[i]==null) 
//			{
//				ElencoConti[i]=newConto;
//				return true;
//			}
//			
//		}
//		return false;
		if(!ElencoConti.contains(newConto))
			ElencoConti.add(newConto);

	}
	
	public String toString() 
	{
		String risultato= "Intestatario: " +Nome+ " , " +Cognome+ " , " +CodiceFiscale+ ", " +CAP+ "\n";
		risultato += "Dettaglio conti: \n";	//risultato = risultato + "Dettaglio conti";
		for(ContoCorrente conto : ElencoConti) {
			if (conto!= null) {
				risultato += conto+ "\n";
			}

		}
		return risultato;
	}
	
	/*public void stampaDettagliPersona() 
	{
		
		System.out.println("---Informazioni sulla persona: ----");
		System.out.println("");
		System.out.println("Il nome della persona è: " +Nome);
		System.out.println("Il cognome della persona è: " +Cognome);
		System.out.println("Il codice fiscale di "+Nome+" è: " +CodiceFiscale);
		System.out.println("Il CAP di "+Nome+" è: " +CAP);
		System.out.println("I conti correnti associati a "+Nome+" sono: ");
		
		for(ContoCorrente conto : ElencoConti) {
			if (conto!= null) {
				System.out.println(" " +conto);
			}
		}

		
		
	}*/
	
}
