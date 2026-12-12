package br.unirio;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashSet;
import java.util.Random;

public class OrdenacaoTopologica
{
	private class Elo
	{
		/* Identificação do elemento. */
		public int chave;

		/* Número de predecessores. */
		public int contador;

		/* Aponta para o próximo elo da lista. */
		public Elo prox;

		/* Aponta para o primeiro elemento da lista de sucessores. */
		public EloSuc listaSuc;

		public Elo()
		{
			prox = null;
			contador = 0;
			listaSuc = null;
		}

		public Elo(int chave, int contador, Elo prox, EloSuc listaSuc)
		{
			this.chave = chave;
			this.contador = contador;
			this.prox = prox;
			this.listaSuc = listaSuc;
		}
	}

	private class EloSuc
	{
		/* Aponta para o elo que é sucessor. */
		public Elo id;

		/* Aponta para o próximo elemento. */
		public EloSuc prox;

		public EloSuc()
		{
			id = null;
			prox = null;
		}

		public EloSuc(Elo id, EloSuc prox)
		{
			this.id = id;
			this.prox = prox;
		}
	}


	/* Ponteiro (referência) para primeiro elemento da lista. */
	private Elo prim;

	/* Número de elementos na lista. */
	private int n;

	public OrdenacaoTopologica()
	{
		prim = null;
		n = 0;
	}

	/* Método responsável pela leitura do arquivo de entrada. */
	public void realizaLeitura(String nomeEntrada)
	{
		try
		{
			BufferedReader br = new BufferedReader(new FileReader(nomeEntrada));
			String linha = br.readLine();

			while(linha != null)
			{
				linha = linha.trim();

				if(!linha.isEmpty())
				{
					String[] partes = linha.split("<");
					int x = Integer.parseInt(partes[0].trim());
					int y = Integer.parseInt(partes[1].trim());
					insereRelacao(x, y);
				}

				linha = br.readLine();
			}

			br.close();
		}
		catch(IOException e)
		{
			System.out.println("Erro ao ler o arquivo " + nomeEntrada);
		}
	}

	private Elo busca(int chave)
	{
		Elo p = prim;

		while(p != null)
		{
			if(p.chave == chave)
				return p;
			p = p.prox;
		}

		return null;
	}

	private Elo insereFim(int chave)
	{
		Elo novo = new Elo(chave, 0, null, null);

		if(prim == null)
		{
			prim = novo;
		}
		else
		{
			Elo p = prim;
			while(p.prox != null)
				p = p.prox;
			p.prox = novo;
		}

		n++;
		return novo;
	}

	private void insereRelacao(int x, int y)
	{
		Elo ex = busca(x);
		if(ex == null)
			ex = insereFim(x);

		Elo ey = busca(y);
		if(ey == null)
			ey = insereFim(y);

		ligaElos(ex, ey);
	}

	private void ligaElos(Elo ex, Elo ey)
	{
		EloSuc novo = new EloSuc(ey, ex.listaSuc);
		ex.listaSuc = novo;
		ey.contador++;
	}

	/* Método para impressão do estado atual da estrutura de dados. */
	private void debug()
	{
		System.out.println("Debug");

		Elo p = prim;
		while(p != null)
		{
			System.out.print(p.chave + " predecessores: " + p.contador + ", sucessores: ");

			EloSuc s = p.listaSuc;
			while(s != null)
			{
				System.out.print(s.id.chave + " -> ");
				s = s.prox;
			}

			System.out.println("NULL");
			p = p.prox;
		}
	}

	private void separaZeros()
	{
		Elo p = prim;
		Elo q;
		prim = null;

		while(p != null)
		{
			q = p;
			p = q.prox;

			if(q.contador == 0)
			{
				q.prox = prim;
				prim = q;
			}
		}
	}

	private void ordena(boolean imprime)
	{
		Elo ult = prim;

		if(ult != null)
		{
			while(ult.prox != null)
				ult = ult.prox;
		}

		Elo q = prim;

		while(q != null)
		{
			if(imprime)
				System.out.print(q.chave + " ");
			n--;

			EloSuc t = q.listaSuc;
			while(t != null)
			{
				t.id.contador--;

				if(t.id.contador == 0)
				{
					t.id.prox = null;
					ult.prox = t.id;
					ult = t.id;
				}

				q.listaSuc = t.prox;
				t = q.listaSuc;
			}

			prim = q.prox;
			q = prim;
		}

		if(imprime)
			System.out.println();
	}

	/* Método responsável por executar o algoritmo. */
	public boolean executa()
	{
		return executa(true);
	}

	public boolean executa(boolean imprime)
	{
		if(imprime)
			debug();

		separaZeros();

		if(imprime)
			System.out.println("Ordenacao topologica");

		ordena(imprime);

		if(n == 0)
			return true;
		else
			return false;
	}

	public void geraGrafo(int v, int arestas, long semente)
	{
		Random rand = new Random(semente);
		prim = null;
		n = 0;

		int[] ordem = new int[v];
		for(int i = 0; i < v; i++)
			ordem[i] = i;

		for(int i = v - 1; i > 0; i--)
		{
			int j = rand.nextInt(i + 1);
			int aux = ordem[i];
			ordem[i] = ordem[j];
			ordem[j] = aux;
		}

		Elo[] vet = new Elo[v];
		Elo ult = null;
		for(int i = 0; i < v; i++)
		{
			vet[i] = new Elo(i + 1, 0, null, null);
			if(prim == null)
				prim = vet[i];
			else
				ult.prox = vet[i];
			ult = vet[i];
			n++;
		}

		long max = (long) v * (v - 1) / 2;
		if(arestas > max)
			arestas = (int) max;

		HashSet<Long> usadas = new HashSet<Long>();
		int cont = 0;

		while(cont < arestas)
		{
			int a = rand.nextInt(v);
			int b = rand.nextInt(v);

			if(a == b)
				continue;

			if(a > b)
			{
				int aux = a;
				a = b;
				b = aux;
			}

			long codigo = (long) a * v + b;
			if(!usadas.contains(codigo))
			{
				usadas.add(codigo);
				ligaElos(vet[ordem[a]], vet[ordem[b]]);
				cont++;
			}
		}
	}

	public void gravaGrafo(String nomeArquivo)
	{
		try
		{
			PrintWriter pw = new PrintWriter(new FileWriter(nomeArquivo));

			Elo p = prim;
			while(p != null)
			{
				EloSuc s = p.listaSuc;
				while(s != null)
				{
					pw.println(p.chave + " < " + s.id.chave);
					s = s.prox;
				}
				p = p.prox;
			}

			pw.close();
		}
		catch(IOException e)
		{
			System.out.println("Erro ao gravar o arquivo " + nomeArquivo);
		}
	}
}
