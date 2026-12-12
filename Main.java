package br.unirio;

public class Main
{
	public static void main(String args[])
	{
		OrdenacaoTopologica ord = new OrdenacaoTopologica();

		String nomeEntrada = "teste.txt";
		if(args.length > 0)
			nomeEntrada = args[0];

		ord.realizaLeitura(nomeEntrada);

		if(!ord.executa())
			System.out.println("Conjunto não é parcialmente ordenado.");
		else
			System.out.println("Conjunto é parcialmente ordenado.");
	}
}
