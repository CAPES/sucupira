package br.gov.capes.sucupira.coletaonline.validador;

import java.util.List;

import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.PeriodoUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;

public class LinhaPesquisaValidador {
	
	@Inject 
	private ProjetoPesquisaDao projetoPesquisaDao;
	
	@Inject
	private TrabalhoConclusaoDao daoTrabConcl;
	
	@Inject
	private ProducaoDao daoProd;
	
	@Inject
	private LinhaPesquisaDao linhaPesquisaDao;
	
	
	
	public LinhaPesquisaValidador() {
		super();
	}

	public LinhaPesquisaValidador(ProjetoPesquisaDao projetoPesquisaDao, TrabalhoConclusaoDao daoTrabConcl,
			ProducaoDao daoProd, LinhaPesquisaDao linhaPesquisaDao) {
		super();
		this.projetoPesquisaDao = projetoPesquisaDao;
		this.daoTrabConcl = daoTrabConcl;
		this.daoProd = daoProd;
		this.linhaPesquisaDao = linhaPesquisaDao;
	}

	public void validaDadosObrigatorios(LinhaPesquisa linhaPesquisa) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(ValidatorUtil.isEmpty(linhaPesquisa.getNome().trim()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Nome");
		
		if(ValidatorUtil.isEmpty(linhaPesquisa.getDescricao()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Descrição");
		
		if(ValidatorUtil.isEmpty(linhaPesquisa.getAreaConcentracaoPrograma()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Área de Concentração");
		
		if(ValidatorUtil.isEmpty(linhaPesquisa.getDhInicio()))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Data de Início");
		
		if(!ValidatorUtil.validateMaxCaracteres(linhaPesquisa.getNome().trim(), 255, "Nome", null))
			lista.addErro(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES, "Nome", 255);
		
		if(!ValidatorUtil.validateMaxCaracteres(linhaPesquisa.getDescricao(), 4000, "Descrição", null))
			lista.addErro(MensagensArquitetura.LIMITE_MAXIMO_CARACTERES, "Descrição", 4000);
		
		if(ValidatorUtil.isNotEmpty(linhaPesquisa.getDhInicio()) && !ValidatorUtil.validaDate(linhaPesquisa.getDhInicio()))
			lista.addErro(MensagensArquitetura.DATA_INVALIDA, "Data de Início");
		
		if(ValidatorUtil.isNotEmpty(linhaPesquisa.getDhFim())){
			if(!CalendarUtil.isOrdemTemporal(linhaPesquisa.getDhInicio(), linhaPesquisa.getDhFim(), true))
				lista.addErro("Data de Início deve ser posterior ou igual a Data de Fim.");
		}
		
		if(!lista.isEmpty())
			throw new NegocioException(lista);
	}
	
	public void validaCadastro(LinhaPesquisa linhaPesquisa) throws NegocioException {
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if(ValidatorUtil.isEmpty(linhaPesquisa.getNome()))
			throw new NegocioException("Nome não preenchido.");
		
		if(ValidatorUtil.isEmpty(linhaPesquisa.getPrograma())){
			lista.addErro("Nenhum programa foi informado para a linha de pesquisa.");
		}else{
			List<LinhaPesquisa> linhasFromBD = linhaPesquisaDao.findByNomeExato(linhaPesquisa.getNome().toUpperCase().trim(), linhaPesquisa.getPrograma().getId());
			for(LinhaPesquisa linhaBD : linhasFromBD){
				if(linhaBD.getId() != linhaPesquisa.getId()){
					if(PeriodoUtil.isConcomitanteDescartandoHoras(linhaBD.getDhInicio(), linhaBD.getDhFim(), linhaPesquisa.getDhInicio(), linhaPesquisa.getDhFim())){
						lista.addErro("Já existe uma linha de pesquisa com o mesmo nome e período de vigência concomitante.");
					}else if(linhaBD.getAreaConcentracaoPrograma().equals(linhaPesquisa.getAreaConcentracaoPrograma())){
						lista.addErro("Já existe uma linha de pesquisa com o mesmo nome e área de concentração.");
					}
				}
			}
			
			linhaPesquisa.setAreaConcentracaoPrograma(daoProd.findByPrimaryKey(linhaPesquisa.getAreaConcentracaoPrograma()));
			AreaConcentracaoPrograma area = linhaPesquisa.getAreaConcentracaoPrograma();
			
			if(!PeriodoUtil.isInicioFimContidoPeriodo(linhaPesquisa.getDhInicio(), linhaPesquisa.getDhFim(), area.getDataInclusao(), area.getDataExclusao())){
				lista.addErro("A data de início da linha de pesquisa não deve ser anterior à data de início da área de concentração.");
			}
		}
		
		if(!lista.isEmpty()){
			throw new NegocioException(lista);
		}
	}
	
	public void validaRemocao(LinhaPesquisa linhaPesquisa) throws DAOException, NegocioException {
		if(!ValidatorUtil.isEmpty(projetoPesquisaDao.findByLinhaArea(0, linhaPesquisa.getId(), 0, linhaPesquisa.getPrograma().getId())))
			throw new NegocioException(MensagensArquitetura.POSSUI_REFERENCIAS, "Linha de Pesquisa");
		if(!ValidatorUtil.isEmpty(daoTrabConcl.findByLinhaEProjetoPesquisa(linhaPesquisa.getId(), 0)))
			throw new NegocioException(MensagensArquitetura.POSSUI_REFERENCIAS, "Linha de Pesquisa");
		else if(!ValidatorUtil.isEmpty(daoProd.findGeral(null, null, null, null, null, null, linhaPesquisa.getId(), null, null, null, null, null)))
			throw new NegocioException(MensagensArquitetura.POSSUI_REFERENCIAS, "Linha de Pesquisa");
	}

}
