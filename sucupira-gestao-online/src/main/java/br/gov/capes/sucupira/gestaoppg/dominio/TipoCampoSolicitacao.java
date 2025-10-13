package br.gov.capes.sucupira.gestaoppg.dominio;

/*
Classe utilizada para agrupar os tipos de campo das diversas entidades
referência nas solicitações de alteração ou cadastro de dados
 */
public class TipoCampoSolicitacao {

    private static CamposPrograma camposPrograma =  new CamposPrograma();
    private static CamposCurso    camposCurso    =  new CamposCurso();

    //Classe agrupadora dos campos do PROGRAMA
    public static class CamposPrograma {
        public static long CAMPO_NOME_PROGRAMA = 1;
    }

    //Agrupadora dos campos do CURSO
    public static class CamposCurso {
        public static long CAMPO_NOME_CURSO = 1;
        public static long CAMPO_DATA_CURSO = 2;
    }

    public static CamposPrograma getCamposPrograma() {return camposPrograma;}
    public static CamposCurso getCamposCurso() {return camposCurso;}


}
