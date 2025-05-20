package ContoCorrente;
import java.util.*;

public class Avvio {

	public static void main(String[] args)  {
		Persona p1 = new Persona("Mario", "Rossi", "DFGH5476", "80120"); //DUE CONTI ASSOCIAT
		ContoCorrente c1= new ContoCorrente("IT12345", p1);
		p1.aggiungiContoCorrente(c1);

		ContoCorrente c2= new ContoCorrente("IT67845", p1);
		p1.aggiungiContoCorrente(c2);

		ContoCorrente c3= new ContoCorrente("IT67845", p1);
		p1.aggiungiContoCorrente(c3);

		ContoCorrenteConCarta cc1= new ContoCorrenteConCarta("ITERTY123899", p1, "123456789");
		
		//stampaDettagliBanca();
//		
		
		LinkedList <ContoCorrente> elencoContiBanca = new LinkedList();
		elencoContiBanca.add(c1);
		elencoContiBanca.add(c2);
		elencoContiBanca.add(c3);
		elencoContiBanca.add(cc1);
		
		try 
		{
		c1.Versa(300);
		c2.Versa(200);
		c3.Versa(-100);
		cc1.Versa(345);
		} catch (VersamentoErratoException exc) 
		
		
		{
			System.out.println("Versamento errato");
		}
		stampaValoriTotali(elencoContiBanca);
	

		Iterator it = elencoContiBanca.iterator();
		
		while (it.hasNext()) 
		{
			System.out.println(it.next() + " iteratore");
		}
		
		//int i = 1;
		Integer iW1 = Integer.valueOf(3);
		Integer iW2 = new Integer(3);

		int sum = iW1 +iW2;
		System.out.println(sum);
		
		int[] vettore = new int [10];
		try {
			for (int i=0; i<=10; i++)
				vettore[i]=0;
		} catch (Exception e)
		{
			System.out.println("Hai superato la dimnesione dell'array");	
			//System.exit(0);
			System.out.println(e);	

		}
		System.out.println("continua la programmazione");
		
//		ContoCorrenteConCarta cc1= new ContoCorrenteConCarta("ITERTY123899", p1, 0, "123456789");
//		
//		//cc1.IBAN= "IT345678";
//		//cc1.Intestatario=p1;
//		cc1.Versa(300);
//		cc1.aggiungiSpesa(678);
//		//cc1.NumeroCarta="tyuioo12345678";
//		System.out.println(cc1);
//
//		ContoCorrente[] vettoreContiBanca = new ContoCorrente[3]; 
//		vettoreContiBanca[0]= new ContoCorrente("IT123456", p1, 0);
//		vettoreContiBanca[1]= new ContoCorrente("IT654321", p1, 0);
//		vettoreContiBanca[2]= cc1;
//		
//		for (ContoCorrente conto : vettoreContiBanca) {
//			conto.Versa(500);
//			System.out.println(conto);
//		}
		
		//ArrayList mioElenco = new ArrayList();
//		LinkedList mioElenco = new LinkedList();
//
//		mioElenco.add(c1);
//		mioElenco.add(c2);
//		mioElenco.add(c3);
//		
//		for(int i = 0 ;  i < mioElenco.size(); i++) {
//			System.out.println(mioElenco.get(i));
//		}
//		
//		for (Object o : mioElenco) {
//			System.out.println(o);
//		}
//		long initTime = System.nanoTime();
//		for (int i = 0 ; i<10 ; i++ ) {
//			mioElenco.add(i/2, c1);
//		}
//		long endTime = System.nanoTime()-initTime;
//		System.out.println(endTime);
	}



	private static void stampaValoriTotali(LinkedList<ContoCorrente> elencoContiBanca) {
		double somma = 0;
		for (ContoCorrente c : elencoContiBanca) {
			somma += c.Saldo;
		}
		System.out.println("\nTotale: " +somma);
	}

		

	private static void stampaDettagliBanca() {
		//Persona[] banca;

		System.out.println("Benvenuto nella nostra banca 🤑💰💶");
		
		Scanner scanner = new Scanner(System.in);
		
		Persona p1 = new Persona("Mario", "Rossi", "DFGH5476", "80120"); //DUE CONTI ASSOCIATI
		Persona p2 = new Persona("Giulia", "Bianchi", "BNG43567", "80125"); // UN CONTO  ASSOCIATO 
		Persona p3= new Persona ("Roberto", "Andolfi", "GTG78493", "80129");//QUATTRO CONTI ASSOCIATI
		
		System.out.println("Di seguito perfavore inserire il saldo dei conti: ");
		System.out.println("");
		
		//SERVE PER INSERIRE IL SALDO DEL CONTO DELL'UTENTE
		for (int i = 0; i < 2; i++) {
		    System.out.println("Inserisci il saldo del conto numero " + (i + 1) + " "+p1.Nome + ": ");
		    double saldo = scanner.nextDouble();
		    ContoCorrente conto = new ContoCorrente("IT12345" + i, p1); //METTIAMO IL NUMERO DEL CONTO CON +I COSì DOPO QUANDO CI SARà LA NUOVA ITERAZIONE AVREMO UN NUOVO NUMERO CONTO MA SOMMATO DI UNO 
		    p1.aggiungiContoCorrente(conto);
		}
		
		//SERVE PER INSERIRE IL SALDO DEL CONTO DELL'UTENTE
		for (int i = 0; i < 1; i++) {
		    System.out.println("Inserisci il saldo del conto numero " + (i + 1) + " "+p2.Nome + ": ");
		    double saldo = scanner.nextDouble();
		    ContoCorrente conto = new ContoCorrente("IT6789" + i, p2);
		    p2.aggiungiContoCorrente(conto);
		}
		
		//SERVE PER INSERIRE IL SALDO DEL CONTO DELL'UTENTE
		for (int i = 0; i < 4; i++) {
		    System.out.println("Inserisci il saldo del conto numero " + (i + 1) + " "+p3.Nome + ": ");
		    double saldo = scanner.nextDouble();
		    ContoCorrente conto = new ContoCorrente("IT101112" + i ,p3);
		    p3.aggiungiContoCorrente(conto); //VIENE STAMPATO DA TOSTRING DEFINITO NELLA CLASSE CONTOCORRENTE 
		}
		
		
		
		//CONTO CORRENTE ASSOCIATO ALLA PRIMA PERSONA
		/*
		ContoCorrente c1= new ContoCorrente("IT12345", p1); 
		ContoCorrente c2= new ContoCorrente("IT67845", p1);
		
		//CONTO CORRENTE ASSOCIATO ALLA SECONDA PERSONA
		ContoCorrente c3= new ContoCorrente("IT67845", p2);
		
		//CONTO CORRENTE ASSOCIATO ALLA TERZA PERSONA
		ContoCorrente c4= new ContoCorrente("IT65323", p3);
		ContoCorrente c5= new ContoCorrente("IT45642", p3);
		ContoCorrente c6= new ContoCorrente("IT09876", p3);
		ContoCorrente c7= new ContoCorrente("IT10948", p3);


		//ASSOCIAMO IL CONTO CORRENTE ALLA PRIMA PERSONA
		p1.aggiungiContoCorrente(c1);
		p1.aggiungiContoCorrente(c2);
		
		//ASSOCIAMO IL CONTO CORRENTE ALLA SECONDA PERSONA
		p2.aggiungiContoCorrente(c3);
		
		//ASSOCIAMO IL CONTO CORRENTE ALLA TERZA PERSONA
		p3.aggiungiContoCorrente(c4);
		p3.aggiungiContoCorrente(c5);
		p3.aggiungiContoCorrente(c6);
		p3.aggiungiContoCorrente(c7);*/
		
		//System.out.println(p1);
		
		/*banca = new Persona[3]
		 * banca[0]=p1;
		 * banca[1]=p2;
		 * banca[2]=p3;
		 * 
		 * for (Persona p:banca){
		 * 		
		 * }
		 * 
		 * 
		 * */
		
		//CREO UN ARRAY BANCA IN CUI SONO CONTENUTI I VALORI DELLE PERSONE
		Persona[] banca= {p1,p2,p3};
	
		for(Persona persona : banca) { //CREO UN OGGETTO PERSONA, FACCIO UN FOR CHIAMATO FOR EACH, COSì itera automaticamente su ciascun elemento dell'array banca, assegnando ogni volta un elemento a persona
			System.out.println(persona);
		}
		
		
		scanner.close();
	}

}

