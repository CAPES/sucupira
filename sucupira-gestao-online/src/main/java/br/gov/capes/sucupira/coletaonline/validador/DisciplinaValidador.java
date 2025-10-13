package br.gov.capes.sucupira.coletaonline.validador;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaCursoDao;
import br.gov.capes.sucupira.coletaonline.dao.DisciplinaDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.Disciplina;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaAreaConcentracao;
import br.gov.capes.sucupira.coletaonline.dominio.DisciplinaCurso;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.SituacaoCursoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;


public class DisciplinaValidador implements Serializable{
	
	@Inject
	private SituacaoCursoDao situacaoCursoDao;
	
	@Inject @Named("genericDao")
	private GenericDao genericDao;
	
	@Inject
	AreaConcentracaoProgramaDao areaConcentracaoDao;
	
	@Inject
	private DisciplinaDao dao;
	
	@Inject
	DisciplinaCursoDao disciplinaCursoDao;

	public ListaMensagens validaDadosObrigatoriosMBean(Disciplina obj) {
		
		ListaMensagens msg = new ListaMensagens();
		
		List<String> erros = validaRegrasDadosObrigatorios(obj);
		
		if (!erros.isEmpty())
			msg.addErro(erros);
		
		return msg;
	}

	public boolean isDadosObrigatoriosPreenchidos(Disciplina obj) {
		List<String> erros = validaRegrasDadosObrigatorios(obj);
		
		return erros.isEmpty();
	}
	
	public List<String> validaRegrasDadosObrigatorios(Disciplina obj) {
		List<String> erros = new ArrayList<String>();
		
		if (obj != null) {
		
			if (ValidatorUtil.isEmpty(obj.getNome()))
				erros.add(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Nome"));
			
			if (ValidatorUtil.isEmpty(obj.getSigla()))
				erros.add(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Sigla"));
			
			if (ValidatorUtil.isEmpty(obj.getNumero()))
				erros.add(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Número"));
			
			if (ValidatorUtil.isEmpty(obj.getNumero()))
				erros.add(String.format(MensagensArquitetura.NUMERO_FORMATO_INVALIDO, "Número", "Número"));
			
			if (ValidatorUtil.isEmpty(obj.getEmenta()))
				erros.add(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Ementa"));
			
			if (ValidatorUtil.isEmpty(obj.getBibliografia()))
				erros.add(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Bibliografia"));
			
			if (ValidatorUtil.isEmpty(obj.getDataInclusao()))
				erros.add(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Data de Início"));
			
			if (ValidatorUtil.isEmpty(obj.getCursos()))
			erros.add(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Cursos"));
			
			erros.addAll(validateMaxCaracteres(obj));
			
			erros.addAll(validaOrdemTemporal(obj));
			
		} else {
			erros.add("Dados obrigatórios da disciplina não preenchidos.");
		}
		
		return erros;
	}
	
	public List<String> validaOrdemTemporal(Disciplina obj) {
		List<String> lista = new ArrayList<String>();
		Date inicio = obj.getDataInclusao();
		Date fim = obj.getDataExclusao();
		
		if(inicio != null && fim != null){
			if(inicio.getTime() > fim.getTime())
				lista.add(String.format(MensagensArquitetura.DATA_INICIAL_MENOR_FINAL, "Data"));
			else if(inicio.getTime() >= fim.getTime())
				lista.add(String.format(MensagensArquitetura.DATA_FINAL_POSTERIOR_INICIAL, "Data"));
		}
		
		return lista;
	}
	
	public List<String> validateMaxCaracteres(Disciplina obj){
		List<String> erros = new ArrayList<String>();
		
		if(ValidatorUtil.isNotEmpty(obj.getBibliografia()) && ((obj.getBibliografia().replaceAll("\\n|\\r", "")).length() > 32000))
			erros.add(String.format(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES, "Bibliografia", 32000));
		
		if(ValidatorUtil.isNotEmpty(obj.getEmenta()) && ((obj.getEmenta().replaceAll("\\n|\\r", "")).length() > 32000))
			erros.add(String.format(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES, "Ementa", 32000));
		
		return erros;
	}
	
	/*
	 * inicioDisciplina >= inicioArea
	 * inicioDisciplina < fimArea
	 * fimDisciplina <= fimArea
	 * fimDisciplina > inicioArea
	 */
	
	public List<String> validateAssociacaoDisciplinaAreaConcentracao(Disciplina obj){
		
		List<String> lista = new ArrayList<String>();
		
		if (ValidatorUtil.isNotEmpty(obj.getDisciplinaAreaConcentracao())) {
			
			lista = validaAdicaoAreaConcentracao(obj.getDisciplinaAreaConcentracao());
			
			if (!lista.isEmpty())
				return lista;
			
			List<Long> idsAreas = new ArrayList<Long>();
			for (DisciplinaAreaConcentracao da : obj.getDisciplinaAreaConcentracao()) {
				if (!idsAreas.contains(da.getAreaConcentracaoPrograma().getId()))
					idsAreas.add(da.getAreaConcentracaoPrograma().getId());
			}
			
			List<AreaConcentracaoPrograma> areas = situacaoCursoDao.findByField(AreaConcentracaoPrograma.class, "id", idsAreas);
			
			Collection<Curso> cursosSelecionados = obj.getCursos();
			Map<Long, List<AreaConcentracaoPrograma>> mapCursoArea = areaConcentracaoDao.findByCursos(cursosSelecionados);
			
			Map<Curso, SituacaoCurso> situacoes = situacaoCursoDao.findAtualByCursos(SucupiraUtil.getIdsObjetos(cursosSelecionados));
			
			for (DisciplinaAreaConcentracao discArea : obj.getDisciplinaAreaConcentracao()) {
				
				for (AreaConcentracaoPrograma area : areas) {
					if (area.equals(discArea.getAreaConcentracaoPrograma())) {
						discArea.setAreaConcentracaoPrograma(area);
						break;
					}
				}
				
				lista.addAll(validateArea(obj, discArea, mapCursoArea, situacoes));
			}
		}
		
		return lista;
	}

	public List<String> validaAdicaoAreaConcentracao(List<DisciplinaAreaConcentracao> obj) {
		 List<String> lista = new ArrayList<String>();
		List<Long> idsAreasValidacao = new ArrayList<Long>();
		for (DisciplinaAreaConcentracao da : obj) {
			if (!idsAreasValidacao.contains(da.getAreaConcentracaoPrograma().getId()))
				idsAreasValidacao.add(da.getAreaConcentracaoPrograma().getId());
			else {
				lista.add("Área de Concentração já está associada a esta disciplina.");
				return lista;
			}
		}
		return lista;
	}
	

	private List<String> validateArea(Disciplina obj, DisciplinaAreaConcentracao areaConcentracao, 
		Map<Long, List<AreaConcentracaoPrograma>> mapCursoArea, Map<Curso, SituacaoCurso> situacoes) {
		
		List<String> lista = new ArrayList<String>();
		
		if (areaConcentracao == null) {
			lista.add(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, "Área de Concentração"));
			return lista;
		} else {
			
			Collection<Curso> cursosSelecionados = obj.getCursos();
			
			// Valida se existem cursos associados a disciplina
			if (ValidatorUtil.isEmpty(cursosSelecionados)) {
				lista.add("Não existe(m) curso(s) associado(s) a disciplina.");
			} else {
				// Valida a associação da área de concentração com o curso associado a disciplina
				for(Curso c : cursosSelecionados){
					if(!mapCursoArea.containsKey(c.getId()) || !mapCursoArea.get(c.getId()).contains(areaConcentracao.getAreaConcentracaoPrograma())){
						lista.add("Existem áreas de concentração que não pertencem ao(s) curso(s) selecionado(s).");
					}
				}
				
				// Valida se a situação do curso é diferente de EM PROJETO
				for(Curso c : cursosSelecionados){
					if(!situacoes.containsKey(c)) {
						lista.add("Não foi encontrada uma situação atual para o curso " + c.getDescricao() + ".");
					} else if (situacoes.get(c).getTipoSituacao().isEmProjeto()){
						lista.add("Não é possível realizar essa operação, pois existe um curso associado a disciplina que se encontra em projeto.");
					}
				}
				
				lista.addAll(validaAreaConcentracao(obj, areaConcentracao));
			}
		}
	
		return lista;
	}
	
	public List<String> validaAreaConcentracao(Disciplina obj, DisciplinaAreaConcentracao areaConcentracao) {
		
		List<String> lista = new ArrayList<String>();

		if((obj.getDataExclusao() != null && obj.getDataInclusao() != null) 
				&& (areaConcentracao.getAreaConcentracaoPrograma().getDataExclusao() != null && areaConcentracao.getAreaConcentracaoPrograma().getDataInclusao() != null)) {
			// Valida a data de inicio da disciplina com relação a data de inicio da área de concentração
			if(obj.getDataInclusao().before(areaConcentracao.getAreaConcentracaoPrograma().getDataInclusao())){
				lista.add("A área de concentração " + areaConcentracao.getAreaConcentracaoPrograma().getNome() + " foi iniciada depois da data de inicío informado para a disciplina.");
			}
			
			if(!ValidatorUtil.isEmpty(areaConcentracao.getAreaConcentracaoPrograma().getDataExclusao())){
				
				// Valida se a área de concentração é finalizada anterior a disciplina
				if(areaConcentracao.getAreaConcentracaoPrograma().getDataExclusao().before(obj.getDataInclusao()))
					lista.add("A área de concentração " + areaConcentracao.getAreaConcentracaoPrograma().getNome() + " foi finalizada antes do início de vigência da disciplina.");
				
				if(!ValidatorUtil.isEmpty(obj.getDataExclusao())){
					// Valida se a disciplina é encerrada após o encerramento da área de concentração
					if(obj.getDataExclusao().after(areaConcentracao.getAreaConcentracaoPrograma().getDataExclusao()))
						lista.add("A área de concentração " + areaConcentracao.getAreaConcentracaoPrograma().getNome() + " foi finalizada em " + CalendarUtil.format(areaConcentracao.getAreaConcentracaoPrograma().getDataExclusao(), "dd/MM/yyyy") +
								", a mesma deve ser desvinculada da disciplina.");					
					// valida se a área de concentração foi criada após o encerramento da disciplina
					if(areaConcentracao.getAreaConcentracaoPrograma().getDataInclusao().after(obj.getDataExclusao())){
						lista.add("A área de concentração " + areaConcentracao.getAreaConcentracaoPrograma().getNome() + " é iniciada após o período vigente da disciplina.");
					}
				}
				
			}
		}
		
		return lista;
	}
	
	public List<String> validaAssociacaoCurso_Processador(Disciplina obj) {
		List<String> erros = new ArrayList<String>();
		
		for(DisciplinaCurso dc : obj.getDisciplinasCursoRemovidas()){
			if(dc.getId() > 0 && disciplinaCursoDao.existeDependencia(dc.getId()))
				erros.add("Não foi possível desassociar o curso "+ dc.getCurso().getDescricao()+
						" da disciplina, pois ele possui referência(s) com turma(s).");
		}
		
		if(ValidatorUtil.isEmpty(obj.getProgramaInstituicao()))
			erros.add("Não foi possível associar a Disciplina a um Programa em uma Instituição de Ensino. Por Favor, reinicie os procedimentos.");		
		
		Disciplina disciplinaBanco = dao.findBySiglaNumeroPrograma(obj.getSigla(), obj.getNumero(), obj.getPrograma().getId());
		
		if(disciplinaBanco != null && disciplinaBanco.getId() != obj.getId())
			erros.add("O código " + obj.getCodigo() + " já está associado a uma disciplina.");
		
		return erros;
	}
	
	public void validaRemocao(Disciplina disciplina) throws NegocioException {
		if(dao.existeTurmaAssociada(disciplina.getId()))
			throw new NegocioException(MensagensArquitetura.POSSUI_REFERENCIAS, "Disciplina");	
	}
}
