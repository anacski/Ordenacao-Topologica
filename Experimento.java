package br.unirio;

public class Experimento
{
	public static void main(String args[])
	{
		int[] tamanhos = {10, 20, 30, 40, 50, 100, 200, 500, 1000, 5000, 10000, 20000, 30000, 50000, 100000};
		int repeticoes = 10;

		System.out.println("V;E;geracao (ms);leitura (ms);ordenacao (ms);total (ms)");

		for(int i = 0; i < tamanhos.length; i++)
		{
			int v = tamanhos[i];
			int e = 2 * v;
			long totalGeracao = 0;
			long totalLeitura = 0;
			long totalOrdenacao = 0;

			for(int r = 0; r < repeticoes; r++)
			{
				OrdenacaoTopologica gerado = new OrdenacaoTopologica();

				long t0 = System.nanoTime();
				gerado.geraGrafo(v, e, v);
				long t1 = System.nanoTime();
				totalGeracao += t1 - t0;

				gerado.gravaGrafo("grafo_experimento.txt");

				OrdenacaoTopologica ord = new OrdenacaoTopologica();

				t0 = System.nanoTime();
				ord.realizaLeitura("grafo_experimento.txt");
				t1 = System.nanoTime();
				totalLeitura += t1 - t0;

				t0 = System.nanoTime();
				boolean ok = ord.executa(false);
				t1 = System.nanoTime();
				totalOrdenacao += t1 - t0;

				if(!ok)
					System.out.println("Erro: grafo gerado com ciclo! V = " + v);
			}

			double geracao = (totalGeracao / (double) repeticoes) / 1000000.0;
			double leitura = (totalLeitura / (double) repeticoes) / 1000000.0;
			double ordenacao = (totalOrdenacao / (double) repeticoes) / 1000000.0;
			double total = geracao + leitura + ordenacao;

			System.out.printf("%d;%d;%.4f;%.4f;%.4f;%.4f%n", v, e, geracao, leitura, ordenacao, total);
		}
	}
}
