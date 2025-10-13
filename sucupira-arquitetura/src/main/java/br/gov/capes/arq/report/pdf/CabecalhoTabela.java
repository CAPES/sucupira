package br.gov.capes.arq.report.pdf;

import com.itextpdf.text.BaseColor;

public class CabecalhoTabela {

	private String raiz;
	
	private CabecalhoTabela[] filhos;
	
	private BaseColor cor;
	
	public CabecalhoTabela(String raiz) {
		super();
		this.raiz = raiz;
		this.cor = SucupiraITextStyle.corIndiceTabela;
	}

	public CabecalhoTabela(String raiz, CabecalhoTabela[] filhos) {
		super();
		this.raiz = raiz;
		this.filhos = filhos;
		this.cor = SucupiraITextStyle.corIndiceTabela;
	}
	
	public CabecalhoTabela(String raiz, BaseColor cor) {
		super();
		this.raiz = raiz;
		this.cor = cor;
	}
	
	public String getRaiz() {
		return raiz;
	}

	public void setRaiz(String raiz) {
		this.raiz = raiz;
	}

	public CabecalhoTabela[] getFilhos() {
		return filhos;
	}

	public void setFilhos(CabecalhoTabela[] filhos) {
		this.filhos = filhos;
	}

	public BaseColor getCor() {
		return cor;
	}

	public void setCor(BaseColor cor) {
		this.cor = cor;
	}

	public int altura() {

	    if (filhos == null) return 1;
	    
	    int maxFilhos = 0;
	    for (int i = 0 ; i < filhos.length ; i++){
	    	int altura = filhos[i].altura();
	    	if (altura > maxFilhos)
	    		maxFilhos = altura;
	    }

	    return maxFilhos+1;
	}
	
	public int largura(){
		if (filhos == null) return 1;
		
		int maxLargura = 0;
	    for (int i = 0 ; i < filhos.length ; i++){
	    	maxLargura += filhos[i].largura();
	    }

	    return maxLargura;
	}
}
