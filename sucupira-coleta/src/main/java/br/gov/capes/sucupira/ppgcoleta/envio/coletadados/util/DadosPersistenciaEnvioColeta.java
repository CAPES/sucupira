package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.util;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.sucupira.ppgcoleta.dominio.AddBolsaDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscenteAfastamento;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplina;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplinaContexto;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDisciplinaTurmaDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocenteAfastamento;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddEgresso;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddFinanciador;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddMinterDinter;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddOrientacao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddParticipanteExterno;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPosDoc;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducaoRelevante;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPropostaPrograma;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddTrabalhoProducao;

public class DadosPersistenciaEnvioColeta {

	private AddPrograma addPrograma;
	
	private List<AddPropostaPrograma> listaAddPropostaPrograma;
	
	private List<AddDocente> listaAddDocente;
	
	private List<AddDiscente> listaAddDiscente;
	
	private List<AddParticipanteExterno> listaAddParticipanteExterno;
	
	private List<AddOrientacao> listaAddOrientacao;
	
	private List<AddBolsaDiscente> listaAddBolsaDiscente;
	
	private List<AddFinanciador> listaAddFinanciador;
	
	private List<AddContexto> listaAddContexto;
	
	private List<AddMinterDinter> listaAddMinterDinter;
	
	private List<AddDisciplina> listaAddDisciplina;
	
	private List<AddDisciplinaContexto> listaAddDisciplinaContexto;
	
	private List<AddDisciplinaTurmaDocente> listaAddDisciplinaTurmaDocente;
	
	private List<AddProducao> listaAddProducao;
	
	private List<AddProducao> listaAddTrabalhoConclusao;
	
	private List<AddTrabalhoProducao> listaAddTrabalhoProducao;
	
	private List<AddProducaoRelevante> listaAddProducaoRelevante;

	private List<AddPosDoc> listaAddPosDoc;

    private List<AddEgresso> listaAddEgresso;
    
    private List<AddDocenteAfastamento> listaAddAfastamentosDocente;
    
    private List<AddDiscenteAfastamento> listaAddAfastamentosDiscente;
	
	public DadosPersistenciaEnvioColeta(){
		this.listaAddPropostaPrograma = new ArrayList<>();
		this.listaAddDocente = new ArrayList<>();
		this.listaAddDiscente = new ArrayList<>();
		this.listaAddParticipanteExterno = new ArrayList<>();
		this.listaAddOrientacao = new ArrayList<>();
		this.listaAddBolsaDiscente = new ArrayList<>();
		this.listaAddFinanciador = new ArrayList<>();
		this.listaAddContexto = new ArrayList<>();
		this.listaAddMinterDinter = new ArrayList<>();
		this.listaAddDisciplina = new ArrayList<>();
		this.listaAddDisciplinaContexto = new ArrayList<>();
		this.listaAddDisciplinaTurmaDocente = new ArrayList<>();
		this.listaAddProducao = new ArrayList<>();
		this.listaAddTrabalhoConclusao = new ArrayList<>();
		this.listaAddProducaoRelevante = new ArrayList<>();
		this.listaAddPosDoc = new ArrayList<>();
        this.listaAddEgresso = new ArrayList<>();
        this.listaAddAfastamentosDocente = new ArrayList<>();
        this.listaAddAfastamentosDiscente = new ArrayList<>();
	}

	public List<AddDisciplinaContexto> getListaAddDisciplinaContexto() {
		return listaAddDisciplinaContexto;
	}

	public AddPrograma getAddPrograma() {
		return addPrograma;
	}

	public void setAddPrograma(AddPrograma addPrograma) {
		this.addPrograma = addPrograma;
	}

	public List<AddPropostaPrograma> getListaAddPropostaPrograma() {
		return listaAddPropostaPrograma;
	}

	public List<AddDocente> getListaAddDocente() {
		return listaAddDocente;
	}

	public List<AddDiscente> getListaAddDiscente() {
		return listaAddDiscente;
	}

	public List<AddParticipanteExterno> getListaAddParticipanteExterno() {
		return listaAddParticipanteExterno;
	}

	public List<AddFinanciador> getListaAddFinanciador() {
		return listaAddFinanciador;
	}

	public List<AddContexto> getListaAddContexto() {
		return listaAddContexto;
	}

	public List<AddMinterDinter> getListaAddMinterDinter() {
		return listaAddMinterDinter;
	}

	public List<AddDisciplina> getListaAddDisciplina() {
		return listaAddDisciplina;
	}

	public List<AddDisciplinaTurmaDocente> getListaAddDisciplinaTurmaDocente() {
		return listaAddDisciplinaTurmaDocente;
	}

	public List<AddProducao> getListaAddProducao() {
		return listaAddProducao;
	}

	public List<AddProducao> getListaAddTrabalhoConclusao() {
		return listaAddTrabalhoConclusao;
	}

	public List<AddProducaoRelevante> getListaAddProducaoRelevante() {
		return listaAddProducaoRelevante;
	}

	public List<AddTrabalhoProducao> getListaAddTrabalhoProducao() {
		return listaAddTrabalhoProducao;
	}

	public List<AddOrientacao> getListaAddOrientacao() {
		return listaAddOrientacao;
	}

	public List<AddBolsaDiscente> getListaAddBolsaDiscente() {
		return listaAddBolsaDiscente;
	}

	public List<AddPosDoc> getListaAddPosDoc() {return listaAddPosDoc;	}

    public List<AddEgresso> getListaAddEgresso() {      return listaAddEgresso;  }

	public List<AddDocenteAfastamento> getListaAddAfastamentosDocente() {
		return listaAddAfastamentosDocente;
	}

	public void setListaAddAfastamentosDocente(List<AddDocenteAfastamento> listaAddAfastamentosDocente) {
		this.listaAddAfastamentosDocente = listaAddAfastamentosDocente;
	}

	public List<AddDiscenteAfastamento> getListaAddAfastamentosDiscente() {
		return listaAddAfastamentosDiscente;
	}

	public void setListaAddAfastamentosDiscente(List<AddDiscenteAfastamento> listaAddAfastamentosDiscente) {
		this.listaAddAfastamentosDiscente = listaAddAfastamentosDiscente;
	}

	

}
