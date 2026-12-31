package tn.esprit.backend;

import org.junit.jupiter.api.Test;
import tn.esprit.backend.controller.*;
import tn.esprit.backend.entity.*;
import tn.esprit.backend.repository.*;
import tn.esprit.backend.service.impl.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Run real controller and service code with isolated repository doubles. */
class GestionCoverageTest {
    private final EntrepriseRepository companies = mock(EntrepriseRepository.class);
    private final EquipeRepository teams = mock(EquipeRepository.class);
    private final ProjetRepository projects = mock(ProjetRepository.class);
    private final ProjetDetailleRepository details = mock(ProjetDetailleRepository.class);

    private final EntrepriseController companyApi =
            new EntrepriseController(new EntrepriseServiceImpl(companies));
    private final EquipeController teamApi =
            new EquipeController(new EquipeServiceImpl(teams, companies, projects));
    private final ProjetController projectApi =
            new ProjetController(new ProjetServiceImpl(projects));
    private final ProjetDetailleController detailApi =
            new ProjetDetailleController(new ProjetDetailleServiceImpl(details, projects));

    @Test
    void companyCreationReturnsPersistedRecord() {
        Entreprise input = new Entreprise();
        input.setNom("Cloud");
        Entreprise saved = new Entreprise();
        saved.setId(12L);
        saved.setNom(input.getNom());
        when(companies.save(input)).thenReturn(saved);

        assertSame(saved, companyApi.addEntreprise(input));
        verify(companies).save(input);
    }

    @Test
    void companyUpdateSavesEditedRecord() {
        Entreprise edited = new Entreprise();
        edited.setId(12L);
        edited.setNom("DevOps");
        when(companies.save(edited)).thenReturn(edited);

        Entreprise result = companyApi.updateEntreprise(edited);
        assertEquals(Long.valueOf(12L), result.getId());
        assertEquals("DevOps", result.getNom());
        verify(companies).save(edited);
    }

    @Test
    void companyLookupDistinguishesMissingRecords() {
        Entreprise record = new Entreprise();
        when(companies.findById(12L)).thenReturn(Optional.of(record));
        when(companies.findById(99L)).thenReturn(Optional.empty());

        assertSame(record, companyApi.getEntrepriseById(12L));
        assertNull(companyApi.getEntrepriseById(99L));
        verify(companies).findById(99L);
    }

    @Test
    void companyListPreservesAllRecords() {
        List<Entreprise> records = List.of(new Entreprise(), new Entreprise());
        when(companies.findAll()).thenReturn(records);
        assertEquals(records, companyApi.getAllEntreprises());
    }

    @Test
    void companyDeletionTargetsRequestedId() {
        companyApi.deleteEntreprise(12L);
        verify(companies).deleteById(12L);
        verifyNoMoreInteractions(companies);
    }

    @Test
    void teamCreationReturnsPersistedRecord() {
        Equipe input = new Equipe();
        input.setSpecialite("Cloud");
        Equipe saved = new Equipe();
        saved.setId(12L);
        saved.setSpecialite(input.getSpecialite());
        when(teams.save(input)).thenReturn(saved);

        assertSame(saved, teamApi.addEquipe(input));
        verify(teams).save(input);
    }

    @Test
    void teamUpdateSavesEditedRecord() {
        Equipe edited = new Equipe();
        edited.setId(12L);
        edited.setSpecialite("DevOps");
        when(teams.save(edited)).thenReturn(edited);

        Equipe result = teamApi.updateEquipe(edited);
        assertEquals(Long.valueOf(12L), result.getId());
        assertEquals("DevOps", result.getSpecialite());
        verify(teams).save(edited);
    }

    @Test
    void teamLookupDistinguishesMissingRecords() {
        Equipe record = new Equipe();
        when(teams.findById(12L)).thenReturn(Optional.of(record));
        when(teams.findById(99L)).thenReturn(Optional.empty());

        assertSame(record, teamApi.getEquipeById(12L));
        assertNull(teamApi.getEquipeById(99L));
        verify(teams).findById(99L);
    }

    @Test
    void teamListPreservesAllRecords() {
        List<Equipe> records = List.of(new Equipe(), new Equipe());
        when(teams.findAll()).thenReturn(records);
        assertEquals(records, teamApi.getAllEquipes());
    }

    @Test
    void teamDeletionTargetsRequestedId() {
        teamApi.deleteEquipe(12L);
        verify(teams).deleteById(12L);
        verifyNoMoreInteractions(teams);
    }

    @Test
    void projectCreationReturnsPersistedRecord() {
        Projet input = new Projet();
        input.setSujet("Cloud");
        Projet saved = new Projet();
        saved.setId(12L);
        saved.setSujet(input.getSujet());
        when(projects.save(input)).thenReturn(saved);

        assertSame(saved, projectApi.addProjet(input));
        verify(projects).save(input);
    }

    @Test
    void projectUpdateSavesEditedRecord() {
        Projet edited = new Projet();
        edited.setId(12L);
        edited.setSujet("DevOps");
        when(projects.save(edited)).thenReturn(edited);

        Projet result = projectApi.updateProjet(edited);
        assertEquals(Long.valueOf(12L), result.getId());
        assertEquals("DevOps", result.getSujet());
        verify(projects).save(edited);
    }

    @Test
    void projectLookupDistinguishesMissingRecords() {
        Projet record = new Projet();
        when(projects.findById(12L)).thenReturn(Optional.of(record));
        when(projects.findById(99L)).thenReturn(Optional.empty());

        assertSame(record, projectApi.getProjetById(12L));
        assertNull(projectApi.getProjetById(99L));
        verify(projects).findById(99L);
    }

    @Test
    void projectListPreservesAllRecords() {
        List<Projet> records = List.of(new Projet(), new Projet());
        when(projects.findAll()).thenReturn(records);
        assertEquals(records, projectApi.getAllProjets());
    }

    @Test
    void projectDeletionTargetsRequestedId() {
        projectApi.deleteProjet(12L);
        verify(projects).deleteById(12L);
        verifyNoMoreInteractions(projects);
    }

    @Test
    void detailCreationReturnsPersistedRecord() {
        ProjetDetaille input = new ProjetDetaille();
        input.setDescription("Cloud");
        ProjetDetaille saved = new ProjetDetaille();
        saved.setId(12L);
        saved.setDescription(input.getDescription());
        when(details.save(input)).thenReturn(saved);

        assertSame(saved, detailApi.addProjetDetaille(input));
        verify(details).save(input);
    }

    @Test
    void detailUpdateSavesEditedRecord() {
        ProjetDetaille edited = new ProjetDetaille();
        edited.setId(12L);
        edited.setDescription("DevOps");
        when(details.save(edited)).thenReturn(edited);

        ProjetDetaille result = detailApi.updateProjetDetaille(edited);
        assertEquals(Long.valueOf(12L), result.getId());
        assertEquals("DevOps", result.getDescription());
        verify(details).save(edited);
    }

    @Test
    void detailLookupDistinguishesMissingRecords() {
        ProjetDetaille record = new ProjetDetaille();
        when(details.findById(12L)).thenReturn(Optional.of(record));
        when(details.findById(99L)).thenReturn(Optional.empty());

        assertSame(record, detailApi.getProjetDetailleById(12L));
        assertNull(detailApi.getProjetDetailleById(99L));
        verify(details).findById(99L);
    }

    @Test
    void detailListPreservesAllRecords() {
        List<ProjetDetaille> records = List.of(new ProjetDetaille(), new ProjetDetaille());
        when(details.findAll()).thenReturn(records);
        assertEquals(records, detailApi.getAllProjetsDetailles());
    }

    @Test
    void detailDeletionTargetsRequestedId() {
        detailApi.deleteProjetDetaille(12L);
        verify(details).deleteById(12L);
        verifyNoMoreInteractions(details);
    }

    @Test
    void teamFilterUsesCompanyId() {
        List<Equipe> matches = List.of(new Equipe());
        when(teams.findByEntrepriseId(4L)).thenReturn(matches);
        assertEquals(matches, teamApi.getEquipesByEntreprise(4L));
        verify(teams).findByEntrepriseId(4L);
    }

    @Test
    void detailsFilterUsesProjectId() {
        List<ProjetDetaille> matches = List.of(new ProjetDetaille());
        when(details.findByProjetId(7L)).thenReturn(matches);
        assertEquals(matches, detailApi.getProjetDetaillesByProjet(7L));
        verify(details).findByProjetId(7L);
    }

    @Test
    void assigningCompanyUpdatesAndSavesTeam() {
        Equipe team = new Equipe();
        Entreprise company = new Entreprise();
        when(teams.findById(2L)).thenReturn(Optional.of(team));
        when(companies.findById(4L)).thenReturn(Optional.of(company));
        when(teams.save(team)).thenReturn(team);

        assertSame(team, teamApi.assignEquipeToEntreprise(2L, 4L));
        assertSame(company, team.getEntreprise());
        verify(teams).save(team);
    }

    @Test
    void assigningProjectPreservesExistingProjects() {
        Equipe team = new Equipe();
        Projet first = new Projet();
        Projet second = new Projet();
        team.getProjets().add(first);
        when(teams.findById(2L)).thenReturn(Optional.of(team));
        when(projects.findById(7L)).thenReturn(Optional.of(second));
        when(teams.save(team)).thenReturn(team);

        assertSame(team, teamApi.assignEquipeToProjet(2L, 7L));
        assertEquals(List.of(first, second), team.getProjets());
        verify(teams).save(team);
    }

    @Test
    void assigningDetailReplacesPreviousProject() {
        ProjetDetaille detail = new ProjetDetaille();
        detail.setProjet(new Projet());
        Projet project = new Projet();
        when(details.findById(3L)).thenReturn(Optional.of(detail));
        when(projects.findById(7L)).thenReturn(Optional.of(project));
        when(details.save(detail)).thenReturn(detail);

        assertSame(detail, detailApi.assignProjetDetailleToProjet(3L, 7L));
        assertSame(project, detail.getProjet());
        verify(details).save(detail);
    }
}
