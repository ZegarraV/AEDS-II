import java.util.Comparator;
import java.util.NoSuchElementException;

/**
 * Árvore binária de busca balanceada AVL. Herda da ABB a pesquisa, o percurso e a medição;
 * a inserção e a remoção reaproveitam os métodos da ABB e rebalanceiam cada subárvore
 * no retorno da recursão.
 */
public class AVL<K, V> extends ABB<K, V> {

	/**
	 * Construtor da classe.
	 * Cria uma árvore AVL vazia que organiza os elementos pela ordem natural das chaves.
	 */
	public AVL() {
		super();
	}

	/**
	 * Construtor da classe.
	 * Cria uma árvore AVL vazia.
	 * @param comparador o comparador a ser utilizado para organizar os elementos da árvore.
	 */
	public AVL(Comparator<K> comparador) {
		super(comparador);
	}

	/** TODO
	 * Método recursivo responsável por adicionar um item à árvore.
	 * @param raizArvore raiz da árvore ou subárvore em que o item será adicionado.
	 * @param chave chave do item que deverá ser adicionado à árvore.
	 * @param item item que deverá ser adicionado à árvore.
	 * @return a raiz atualizada da árvore ou subárvore balanceada AVL em que o item foi adicionado.
	 */
	@Override
	protected No<K, V> inserir(No<K, V> raizArvore, K chave, V item) {
		// A ABB insere o item e chama recursivamente este método (polimorfismo) nas subárvores.
		// Por isso, o balanceamento acontece em todos os nós do caminho percorrido, e não somente na raiz da árvore:
		// ao voltar da recursão, cada nó do caminho da raiz até o novo item pode ter tido a altura de uma
		// de suas subárvores alterada e, portanto, pode ter ficado com fator de balanceamento 2 ou -2.
		// Se só a raiz fosse verificada, um desbalanceamento em um nó mais profundo não seria corrigido.
		return balancear(super.inserir(raizArvore, chave, item));
	}

	/** TODO
	 * Método recursivo responsável por localizar na árvore ou subárvore o antecessor do nó que deverá ser retirado.
	 * @param itemRetirar referência ao nó que armazena o item que deverá ser retirado da árvore.
	 * @param raizArvore raiz da árvore ou subárvore em que o antecessor do nó que deverá ser retirado deverá ser localizado.
	 * @return a raiz atualizada da árvore ou subárvore balanceada AVL após a remoção do antecessor do nó que foi retirado da árvore.
	 */
	@Override
	protected No<K, V> removerNoAntecessor(No<K, V> itemRetirar, No<K, V> raizArvore) {
		// Mesma justificativa de inserir: a remoção do antecessor percorre um caminho até o nó mais à direita
		// da subárvore esquerda, e todos os nós desse caminho tiveram a altura de alguma subárvore alterada.
		// Por isso, cada um deles é balanceado no retorno da recursão, e não somente a raiz da árvore.
		return balancear(super.removerNoAntecessor(itemRetirar, raizArvore));
	}

	/** TODO
	 * Método recursivo responsável por localizar um item na árvore e retirá-lo da árvore.
	 * @param raizArvore raiz da árvore ou subárvore da qual o item será retirado.
	 * @param chaveRemover chave do item que deverá ser localizado e removido da árvore.
	 * @return a raiz atualizada da árvore ou subárvore balanceada AVL da qual o item foi retirado.
	 */
	@Override
	protected No<K, V> remover(No<K, V> raizArvore, K chaveRemover) {
		// Mesma justificativa de inserir: a remoção percorre um caminho da raiz até o nó retirado
		// (e, se for o caso, até o seu antecessor), e todos os nós desse caminho podem ter ficado
		// desbalanceados. Por isso, cada nó é balanceado no retorno da recursão, e não somente a raiz da árvore.
		return balancear(super.remover(raizArvore, chaveRemover));
	}

	/** TODO
	 * Retorna uma lista com os itens cujas chaves estão no intervalo [deOnde, ateOnde],
	 * em ordem crescente de chave. Subárvores inteiramente fora do intervalo não são visitadas.
	 * @param deOnde início do intervalo (inclusive).
	 * @param ateOnde fim do intervalo (inclusive).
	 * @return lista com os itens do intervalo, em ordem crescente de chave (vazia, se não houver itens).
	 * @throws IllegalArgumentException caso deOnde seja maior do que ateOnde.
	 */
	public Lista<V> recortar(K deOnde, K ateOnde) {

		iniciarMedicao();
		try {
			if (comparar(deOnde, ateOnde) > 0) {
				throw new IllegalArgumentException("O início do intervalo não pode ser maior do que o fim.");
			}
			Lista<V> itens = new Lista<>();
			recortar(raiz, deOnde, ateOnde, itens);
			return itens;
		} finally {
			finalizarMedicao();
		}
	}

	/**
	 * Método recursivo que percorre, em ordem, apenas as subárvores que podem conter chaves do intervalo
	 * [deOnde, ateOnde], acrescentando ao final da lista os itens encontrados.
	 */
	private void recortar(No<K, V> raizArvore, K deOnde, K ateOnde, Lista<V> itens) {

		if (raizArvore == null) {
			return;
		}
		int comparaInicio = comparar(deOnde, raizArvore.getChave());
		if (comparaInicio > 0) {
			// a chave do nó é menor do que o início do intervalo: o nó e sua subárvore esquerda estão fora
			recortar(raizArvore.getDireita(), deOnde, ateOnde, itens);
			return;
		}
		int comparaFim = comparar(raizArvore.getChave(), ateOnde);
		if (comparaInicio < 0) {
			// a chave do nó é maior do que o início do intervalo: a subárvore esquerda pode ter chaves no intervalo
			recortar(raizArvore.getEsquerda(), deOnde, ateOnde, itens);
		}
		if (comparaFim <= 0) {
			itens.inserirFinal(raizArvore.getItem());
		}
		if (comparaFim < 0) {
			// a chave do nó é menor do que o fim do intervalo: a subárvore direita pode ter chaves no intervalo
			recortar(raizArvore.getDireita(), deOnde, ateOnde, itens);
		}
	}

	/** TODO
	 * Retorna o item de menor chave maior ou igual à chave informada (função teto),
	 * percorrendo um único caminho a partir da raiz.
	 * @param chave chave de referência.
	 * @return o item de menor chave maior ou igual a chave.
	 * @throws java.util.NoSuchElementException caso todas as chaves da árvore sejam menores do que chave.
	 */
	public V teto(K chave) {

		iniciarMedicao();
		try {
			No<K, V> atual = raiz;
			No<K, V> candidato = null;
			while (atual != null) {
				int comparacao = comparar(chave, atual.getChave());
				if (comparacao == 0) {
					return atual.getItem();
				} else if (comparacao < 0) {
					// a chave do nó é maior do que a procurada: é um candidato, mas pode haver um menor à esquerda
					candidato = atual;
					atual = atual.getEsquerda();
				} else {
					atual = atual.getDireita();
				}
			}
			if (candidato == null) {
				throw new NoSuchElementException("Todas as chaves da árvore são menores do que a chave informada.");
			}
			return candidato.getItem();
		} finally {
			finalizarMedicao();
		}
	}

	/** TODO
	 * Verifica o fator de balanceamento da raiz da subárvore e, se for 2 ou -2,
	 * aplica a rotação simples ou dupla adequada. Caso contrário, apenas atualiza a altura da raiz.
	 * @param raizArvore raiz da subárvore a ser balanceada.
	 * @return a raiz da subárvore balanceada.
	 */
	private No<K, V> balancear(No<K, V> raizArvore) {

		if (raizArvore == null) {
			return null;
		}
		int fator = raizArvore.getFatorBalanceamento();
		if (fator == 2) {
			// desbalanceada à esquerda; se o filho esquerdo pende para a direita, é uma rotação dupla
			if (raizArvore.getEsquerda().getFatorBalanceamento() == -1) {
				raizArvore.setEsquerda(rotacionarEsquerda(raizArvore.getEsquerda()));
			}
			return rotacionarDireita(raizArvore);
		} else if (fator == -2) {
			// desbalanceada à direita (caso simétrico)
			if (raizArvore.getDireita().getFatorBalanceamento() == 1) {
				raizArvore.setDireita(rotacionarDireita(raizArvore.getDireita()));
			}
			return rotacionarEsquerda(raizArvore);
		}
		raizArvore.setAltura();
		return raizArvore;
	}

	/** TODO
	 * Rotação simples à direita em torno do nó p.
	 * @param p raiz da subárvore desbalanceada à esquerda.
	 * @return a nova raiz da subárvore (o antigo filho à esquerda de p).
	 */
	private No<K, V> rotacionarDireita(No<K, V> p) {

		No<K, V> novaRaiz = p.getEsquerda();
		p.setEsquerda(novaRaiz.getDireita());
		novaRaiz.setDireita(p);
		p.setAltura();
		novaRaiz.setAltura();
		return novaRaiz;
	}

	/** TODO
	 * Rotação simples à esquerda em torno do nó p.
	 * @param p raiz da subárvore desbalanceada à direita.
	 * @return a nova raiz da subárvore (o antigo filho à direita de p).
	 */
	private No<K, V> rotacionarEsquerda(No<K, V> p) {

		No<K, V> novaRaiz = p.getDireita();
		p.setDireita(novaRaiz.getEsquerda());
		novaRaiz.setEsquerda(p);
		p.setAltura();
		novaRaiz.setAltura();
		return novaRaiz;
	}
}
