package br.gov.capes.sucupira.minter_dinter.solicitacao.helper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;

public class TipoMinterDinterHelper {

	private static final Map<ProgramaModalidade,List<TipoMinterDinter>> MAPA_MODALIDADE_TIPO;
	
	private static final Map<GrauAcademico,List<TipoMinterDinter>> MAPA_GRAU_TIPO;
	
	private static final Map<GrauAcademico,List<TipoMinterDinter>> MAPA_GRAU_TIPO_LISTAGEM;
	
	private static final List<TipoMinterDinter> LISTA_TIPOS_INTERNACIONAIS;
	
	static{
		ProgramaModalidade academico = new ProgramaModalidade(ProgramaModalidade.ACADEMICO);
		ProgramaModalidade profissional = new ProgramaModalidade(ProgramaModalidade.PROFISSIONAL);
		
		GrauAcademico mestradoAcademico = new GrauAcademico(GrauAcademico.MESTRADO_ACADEMICO);
		GrauAcademico doutoradoAcademico = new GrauAcademico(GrauAcademico.DOUTORADO);
		GrauAcademico mestradoProfissional = new GrauAcademico(GrauAcademico.MESTRADO_PROFISSIONAL);
		GrauAcademico doutoradoProfissional = new GrauAcademico(GrauAcademico.DOUTORADO_PROFISSIONAL);
		
		TipoMinterDinter minter = new TipoMinterDinter(TipoMinterDinter.MINTER);
		TipoMinterDinter minterInter = new TipoMinterDinter(TipoMinterDinter.MINTER_INTERNACIONAL);
		TipoMinterDinter dinter = new TipoMinterDinter(TipoMinterDinter.DINTER);
		TipoMinterDinter dinterInter = new TipoMinterDinter(TipoMinterDinter.DINTER_INTERNACIONAL);
		TipoMinterDinter turmaforaSedeMestrado = new TipoMinterDinter(TipoMinterDinter.TURMA_FORA_SEDE_MESTRADO);
		TipoMinterDinter turmaForaSedeMestradoInter = new TipoMinterDinter(TipoMinterDinter.TURMA_FORA_SEDE_INTERNACIONAL_MESTRADO);
		TipoMinterDinter turmaforaSedeDoutorado = new TipoMinterDinter(TipoMinterDinter.TURMA_FORA_SEDE_DOUTORADO);
		TipoMinterDinter turmaForaSedeDoutoradoInter = new TipoMinterDinter(TipoMinterDinter.TURMA_FORA_SEDE_INTERNACIONAL_DOUTORADO);
		TipoMinterDinter pciMestrado = new TipoMinterDinter(TipoMinterDinter.PCI_MESTRADO);
		TipoMinterDinter pciDoutorado = new TipoMinterDinter(TipoMinterDinter.PCI_DOUTORADO);
		TipoMinterDinter pciMestradoInternacional = new TipoMinterDinter(TipoMinterDinter.PCI_MESTRADO_INTERNACIONAL);
		TipoMinterDinter pciDoutoradoInternacional = new TipoMinterDinter(TipoMinterDinter.PCI_DOUTORADO_INTERNACIONAL);
		
		MAPA_MODALIDADE_TIPO = new HashMap<>();
		MAPA_MODALIDADE_TIPO.put(academico, new ArrayList<TipoMinterDinter>());
		MAPA_MODALIDADE_TIPO.get(academico).add(pciMestrado);
		MAPA_MODALIDADE_TIPO.get(academico).add(pciMestradoInternacional);
		MAPA_MODALIDADE_TIPO.get(academico).add(pciDoutorado);
		MAPA_MODALIDADE_TIPO.get(academico).add(pciDoutoradoInternacional);
		MAPA_MODALIDADE_TIPO.put(profissional, new ArrayList<TipoMinterDinter>());
		MAPA_MODALIDADE_TIPO.get(profissional).add(pciMestrado);
		MAPA_MODALIDADE_TIPO.get(profissional).add(pciMestradoInternacional);
		MAPA_MODALIDADE_TIPO.get(profissional).add(pciDoutorado);
		MAPA_MODALIDADE_TIPO.get(profissional).add(pciDoutoradoInternacional);
		
		MAPA_GRAU_TIPO = new HashMap<>();
		MAPA_GRAU_TIPO.put(mestradoAcademico, new ArrayList<TipoMinterDinter>());
		MAPA_GRAU_TIPO.get(mestradoAcademico).add(pciMestrado);
		MAPA_GRAU_TIPO.get(mestradoAcademico).add(pciMestradoInternacional);
		MAPA_GRAU_TIPO.put(doutoradoAcademico, new ArrayList<TipoMinterDinter>());
		MAPA_GRAU_TIPO.get(doutoradoAcademico).add(pciDoutorado);
		MAPA_GRAU_TIPO.get(doutoradoAcademico).add(pciDoutoradoInternacional);
		MAPA_GRAU_TIPO.put(mestradoProfissional, new ArrayList<TipoMinterDinter>());
		MAPA_GRAU_TIPO.get(mestradoProfissional).add(pciMestrado);
		MAPA_GRAU_TIPO.get(mestradoProfissional).add(pciMestradoInternacional);
		MAPA_GRAU_TIPO.put(doutoradoProfissional, new ArrayList<TipoMinterDinter>());
		MAPA_GRAU_TIPO.get(doutoradoProfissional).add(pciDoutorado);
		MAPA_GRAU_TIPO.get(doutoradoProfissional).add(pciDoutoradoInternacional);
		
		MAPA_GRAU_TIPO_LISTAGEM = new HashMap<>();
		MAPA_GRAU_TIPO_LISTAGEM.put(mestradoAcademico, new ArrayList<TipoMinterDinter>());
		MAPA_GRAU_TIPO_LISTAGEM.get(mestradoAcademico).add(pciMestrado);
		MAPA_GRAU_TIPO_LISTAGEM.get(mestradoAcademico).add(pciMestradoInternacional);
		MAPA_GRAU_TIPO_LISTAGEM.get(mestradoAcademico).add(minter);
		MAPA_GRAU_TIPO_LISTAGEM.get(mestradoAcademico).add(minterInter);
		MAPA_GRAU_TIPO_LISTAGEM.put(doutoradoAcademico, new ArrayList<TipoMinterDinter>());
		MAPA_GRAU_TIPO_LISTAGEM.get(doutoradoAcademico).add(pciDoutorado);
		MAPA_GRAU_TIPO_LISTAGEM.get(doutoradoAcademico).add(pciDoutoradoInternacional);
		MAPA_GRAU_TIPO_LISTAGEM.get(doutoradoAcademico).add(dinter);
		MAPA_GRAU_TIPO_LISTAGEM.get(doutoradoAcademico).add(dinterInter);
		MAPA_GRAU_TIPO_LISTAGEM.put(mestradoProfissional, new ArrayList<TipoMinterDinter>());
		MAPA_GRAU_TIPO_LISTAGEM.get(mestradoProfissional).add(pciMestrado);
		MAPA_GRAU_TIPO_LISTAGEM.get(mestradoProfissional).add(pciMestradoInternacional);
		MAPA_GRAU_TIPO_LISTAGEM.get(mestradoProfissional).add(turmaforaSedeMestrado);
		MAPA_GRAU_TIPO_LISTAGEM.get(mestradoProfissional).add(turmaForaSedeMestradoInter);
		MAPA_GRAU_TIPO_LISTAGEM.put(doutoradoProfissional, new ArrayList<TipoMinterDinter>());
		MAPA_GRAU_TIPO_LISTAGEM.get(doutoradoProfissional).add(pciDoutorado);
		MAPA_GRAU_TIPO_LISTAGEM.get(doutoradoProfissional).add(pciDoutoradoInternacional);
		MAPA_GRAU_TIPO_LISTAGEM.get(doutoradoProfissional).add(turmaforaSedeDoutorado);
		MAPA_GRAU_TIPO_LISTAGEM.get(doutoradoProfissional).add(turmaForaSedeDoutoradoInter);
		
		LISTA_TIPOS_INTERNACIONAIS = new ArrayList<>();
		LISTA_TIPOS_INTERNACIONAIS.add(minterInter);
		LISTA_TIPOS_INTERNACIONAIS.add(dinterInter);
		LISTA_TIPOS_INTERNACIONAIS.add(turmaForaSedeMestradoInter);
		LISTA_TIPOS_INTERNACIONAIS.add(turmaForaSedeDoutoradoInter);
		LISTA_TIPOS_INTERNACIONAIS.add(pciMestradoInternacional);
		LISTA_TIPOS_INTERNACIONAIS.add(pciDoutoradoInternacional);
	}
	
	public static List<TipoMinterDinter> getTiposByModalidade(ProgramaModalidade modalidade){
		if (MAPA_MODALIDADE_TIPO.containsKey(modalidade))
			return MAPA_MODALIDADE_TIPO.get(modalidade);
		
		return null;
	}
	
	public static List<TipoMinterDinter> getTiposByGrauAcademico(GrauAcademico grau){
		if (MAPA_GRAU_TIPO.containsKey(grau))
			return MAPA_GRAU_TIPO.get(grau);
		
		return null;
	}
	
	public static List<TipoMinterDinter> getTiposByGrauAcademicoListagem(GrauAcademico grau){
		if (MAPA_GRAU_TIPO_LISTAGEM.containsKey(grau))
			return MAPA_GRAU_TIPO_LISTAGEM.get(grau);
		
		return null;
	}
	
	public static ProgramaModalidade getModalidadesByTipo(TipoMinterDinter tipo){
		for (Entry<ProgramaModalidade,List<TipoMinterDinter>> pares : MAPA_MODALIDADE_TIPO.entrySet()){
			if (pares.getValue().contains(tipo)){
				return pares.getKey();
			}
		}
		
		return null;
	}
	
	public static GrauAcademico getGrausByTipo(TipoMinterDinter tipo){
		for (Entry<GrauAcademico,List<TipoMinterDinter>> pares : MAPA_GRAU_TIPO.entrySet()){
			if (pares.getValue().contains(tipo)){
				return pares.getKey();
			}
		}
		
		return null;
	}
	
	public static String getDenominacaoModalidadesByTipo(TipoMinterDinter tipo){
		for (Entry<ProgramaModalidade,List<TipoMinterDinter>> pares : MAPA_MODALIDADE_TIPO.entrySet()){
			String denominacao = ProgramaModalidade.getNomeById(pares.getKey().getId());
			if (pares.getValue().contains(tipo)){
				return denominacao;
			}
		}
		
		return null;
	}
	
	public static String getDenominacaoGrausByTipo(TipoMinterDinter tipo){
		for (Entry<GrauAcademico,List<TipoMinterDinter>> pares : MAPA_GRAU_TIPO.entrySet()){
			String denominacao = GrauAcademico.getDescricao(pares.getKey().getId());
			if (pares.getValue().contains(tipo)){
				return denominacao;
			}
		}
		
		return null;
	}
	
	public static boolean isTipoInternacional(TipoMinterDinter tipo){
		return LISTA_TIPOS_INTERNACIONAIS.contains(tipo);
	}
}
