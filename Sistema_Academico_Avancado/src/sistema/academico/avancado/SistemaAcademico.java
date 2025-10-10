/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package sistema.academico.avancado;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.List;
import static javax.swing.JFrame.EXIT_ON_CLOSE;

// MODELOS
abstract class Pessoa implements Serializable {
    protected String nome, bi, genero, email;
    protected int idade;

    public Pessoa(String nome, String bi, int idade, String genero, String email) {
        this.nome = nome; this.bi = bi; this.idade = idade;
        this.genero = genero; this.email = email;
    }

    public String getNome() { return nome; }
}

class Aluno extends Pessoa {

    private final String numeroMatricula;
    private final String curso;
    private final String tipoAluno;
    private final double mediaFinal;

    public Aluno(String nome, String bi, int idade, String genero, String email,
                 String numeroMatricula, String curso, String tipoAluno, double mediaFinal) {
        super(nome, bi, idade, genero, email);
        this.numeroMatricula = numeroMatricula;
        this.curso = curso;
        this.tipoAluno = tipoAluno;
        this.mediaFinal = mediaFinal;
    }

    public boolean isAprovado() { return mediaFinal >= 10; }

    public boolean isIsento() {
        return tipoAluno.equalsIgnoreCase("Bolseiro") && mediaFinal >= 17;
    }

    public double calcularMensalidade() {
        if (tipoAluno.equalsIgnoreCase("Bolseiro")) {
            return mediaFinal >= 17 ? 0 : 0.3;
        }
        return 1.0;
    }

    public String getTipo() { return tipoAluno; }

    public double getMediaFinal() { return mediaFinal; }

    @Override
    public String toString() {
        return nome + " - " + tipoAluno + " - Média: " + mediaFinal +
                " - Mensalidade: " + (calcularMensalidade() * 100) + "%";
    }
}

class Professor extends Pessoa {

    private final String disciplina;
    private final String nivelAcademico;
    private final String regime;
    private final double salario;

    public Professor(String nome, String bi, int idade, String genero, String email,
                     String disciplina, String nivelAcademico, double salario, String regime) {
        super(nome, bi, idade, genero, email);
        this.disciplina = disciplina;
        this.nivelAcademico = nivelAcademico;
        this.salario = salario;
        this.regime = regime;
    }

    public String getDisciplina() { return disciplina; }

    @Override
    public String toString() {
        return nome + " - " + disciplina + " - " + nivelAcademico;
    }
}

// PERSISTÊNCIA
class GestorDados {
    private static final String ARQ_ALUNOS = "alunos.dat";
    private static final String ARQ_PROFESSORES = "professores.dat";

    public static void salvar(Object obj, String filename) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filename))) {
            out.writeObject(obj);
        } catch (IOException e) {
        }
    }

    public static Object carregar(String filename) {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filename))) {
            return in.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public static void exportarTxt(List<?> lista, String caminho) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(caminho))) {
            for (Object o : lista) {
                pw.println(o.toString());
            }
        } catch (IOException e) {
        }
    }
}

// GUI PRINCIPAL
public class SistemaAcademico extends JFrame {
    private final List<Aluno> alunos;
    private final List<Professor> professores;

    public SistemaAcademico() {
        super("Sistema Acadêmico Avançado");
        alunos = (List<Aluno>) GestorDados.carregar("alunos.dat");
        professores = (List<Professor>) GestorDados.carregar("professores.dat");

        setLayout(new GridLayout(3, 2, 10, 10));
        JButton btnAluno = new JButton("Cadastrar Aluno");
        JButton btnProfessor = new JButton("Cadastrar Professor");
        JButton btnListarAlunos = new JButton("Relatório de Alunos");
        JButton btnListarProfs = new JButton("Relatório de Professores");
        JButton btnSalvar = new JButton("Salvar Tudo");
        JButton btnExportar = new JButton("Exportar TXT");

        add(btnAluno);
        add(btnProfessor);
        add(btnListarAlunos);
        add(btnListarProfs);
        add(btnSalvar);
        add(btnExportar);

        // AÇÕES
        btnAluno.addActionListener(e -> cadastrarAluno());
        btnProfessor.addActionListener(e -> cadastrarProfessor());
        btnListarAlunos.addActionListener(e -> mostrarRelatorioAlunos());
        btnListarProfs.addActionListener(e -> mostrarRelatorioProfessores());
        btnSalvar.addActionListener(e -> salvarDados());
        btnExportar.addActionListener(e -> exportarTxts());

        setSize(500, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void cadastrarAluno() {
        JTextField nome = new JTextField(), bi = new JTextField(), idade = new JTextField(), genero = new JTextField(), email = new JTextField();
        JTextField matricula = new JTextField(), curso = new JTextField(), tipo = new JTextField(), media = new JTextField();

        Object[] msg = {
                "Nome:", nome,
                "BI:", bi,
                "Idade:", idade,
                "Gênero:", genero,
                "Email:", email,
                "Nº Matrícula:", matricula,
                "Curso:", curso,
                "Tipo (Bolseiro ou Não-Bolseiro):", tipo,
                "Média Final:", media
        };

        int opt = JOptionPane.showConfirmDialog(this, msg, "Cadastro de Aluno", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            Aluno a = new Aluno(nome.getText(), bi.getText(), Integer.parseInt(idade.getText()), genero.getText(),
                    email.getText(), matricula.getText(), curso.getText(), tipo.getText(), Double.parseDouble(media.getText()));
            alunos.add(a);
            JOptionPane.showMessageDialog(this, "Aluno cadastrado!");
        }
    }

    private void cadastrarProfessor() {
        JTextField nome = new JTextField(), bi = new JTextField(), idade = new JTextField(), genero = new JTextField(), email = new JTextField();
        JTextField disciplina = new JTextField(), nivel = new JTextField(), salario = new JTextField(), regime = new JTextField();

        Object[] msg = {
                "Nome:", nome,
                "BI:", bi,
                "Idade:", idade,
                "Gênero:", genero,
                "Email:", email,
                "Disciplina:", disciplina,
                "Nível Acadêmico:", nivel,
                "Salário:", salario,
                "Regime (Integral ou Parcial):", regime
        };

        int opt = JOptionPane.showConfirmDialog(this, msg, "Cadastro de Professor", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            Professor p = new Professor(nome.getText(), bi.getText(), Integer.parseInt(idade.getText()), genero.getText(),
                    email.getText(), disciplina.getText(), nivel.getText(), Double.parseDouble(salario.getText()), regime.getText());
            professores.add(p);
            JOptionPane.showMessageDialog(this, "Professor cadastrado!");
        }
    }

    private void mostrarRelatorioAlunos() {
        JTextArea area = new JTextArea(20, 40);
        listarRecursivo(alunos, 0, area);
        JScrollPane scroll = new JScrollPane(area);
        JOptionPane.showMessageDialog(this, scroll, "Relatório de Alunos", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarRelatorioProfessores() {
        JTextArea area = new JTextArea(20, 40);
        for (Professor p : professores) {
            area.append(p.toString() + "\n");
        }
        JScrollPane scroll = new JScrollPane(area);
        JOptionPane.showMessageDialog(this, scroll, "Relatório de Professores", JOptionPane.INFORMATION_MESSAGE);
    }

    private void listarRecursivo(List<Aluno> lista, int index, JTextArea area) {
        if (index >= lista.size()) return;
        area.append(lista.get(index).toString() + "\n");
        listarRecursivo(lista, index + 1, area);
    }

    private void salvarDados() {
        GestorDados.salvar(alunos, "alunos.dat");
        GestorDados.salvar(professores, "professores.dat");
        JOptionPane.showMessageDialog(this, "Dados salvos com sucesso.");
    }

    private void exportarTxts() {
        GestorDados.exportarTxt(alunos, "relatorio_alunos.txt");
        GestorDados.exportarTxt(professores, "relatorio_professores.txt");
        JOptionPane.showMessageDialog(this, "Relatórios exportados!");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SistemaAcademico());
    }
}
