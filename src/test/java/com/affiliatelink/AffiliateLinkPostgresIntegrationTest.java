
package com.affiliatelink;

import com.affiliatelink.offer.dto.CreateCampaignReq;
import com.affiliatelink.offer.dto.CreateOfferReq;
import com.affiliatelink.offer.model.*;
import com.affiliatelink.offer.repository.*;
import com.affiliatelink.offer.service.CampaignServiceImp;
import com.affiliatelink.offer.service.OfferServiceImp;
import com.affiliatelink.profile.model.AdvertiserProfile;
import com.affiliatelink.profile.model.PublisherProfile;
import com.affiliatelink.profile.model.Status;
import com.affiliatelink.profile.repository.AdvertiserProfileRepository;
import com.affiliatelink.profile.repository.ProfileRepository;
import com.affiliatelink.profile.repository.PublisherProfileRepository;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.springframework.dao.DataIntegrityViolationException;

import org.springframework.security.test.context.support.WithMockUser;



@SpringBootTest
@Testcontainers
@Transactional
class AffiliateLinkPostgresIntegrationTest {

    private static final String TEST_PASSWORD = "TestPassword123!";

    @Container
    static final PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:16-alpine");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private OfferRepository offerRepository;

    @Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private AdvertiserProfileRepository advertiserRepository;

    @Autowired
    private PublisherProfileRepository publisherRepository;

    @Autowired
    private OfferServiceImp offerService;

    @Autowired
    private CampaignServiceImp campaignService;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;


    // =========================
    // FLYWAY
    // =========================

    @Test
    void shouldRunFlywayMigrations() {

        Integer migrationCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history WHERE success = true",
                Integer.class
        );

        assertThat(migrationCount).isNotNull();
        assertThat(migrationCount).isGreaterThanOrEqualTo(5);
    }


    // =========================
    // TAGS
    // =========================

    @Test
    void shouldInsertTagOnlyOnce() {

        tagRepository.insertIfNotExists("java");
        tagRepository.insertIfNotExists("java");

        assertThat(tagRepository.count()).isEqualTo(1);
        assertThat(tagRepository.findByName("java")).isPresent();
    }


    // =========================
    // OFFER REPOSITORY
    // =========================

    @Test
    void shouldSaveOfferAndFindItUsingSpecifications() {

        Tag java = tagRepository.saveAndFlush(new Tag("java"));

        Offer offer = createOffer(10L, "Spring Boot course", Niche.TECH);
        offer.addTag(java);

        Offer saved = offerRepository.saveAndFlush(offer);

        entityManager.clear();

        Offer found = offerRepository.findById(saved.getId()).orElseThrow();

        assertThat(found.getTitle()).isEqualTo("Spring Boot course");
        assertThat(found.getTags())
                .extracting(Tag::getName)
                .contains("java");

        List<Offer> results = offerRepository.findAll(
                OfferSpecifications.hasNiche(Niche.TECH)
                        .and(OfferSpecifications.hasAdvertiser(10L))
                        .and(OfferSpecifications.hasTag(" JAVA "))
                        .and(OfferSpecifications.titleContains("spring"))
        );

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getId()).isEqualTo(saved.getId());
    }

    @Test
    void shouldIgnoreEmptySpecificationFilters() {

        Offer offer = offerRepository.saveAndFlush(
                createOffer(20L, "Another offer", Niche.GAMING)
        );

        List<Offer> results = offerRepository.findAll(
                OfferSpecifications.hasNiche(null)
                        .and(OfferSpecifications.hasAdvertiser(null))
                        .and(OfferSpecifications.hasTag(" "))
                        .and(OfferSpecifications.titleContains(null))
        );

        assertThat(results)
                .extracting(Offer::getId)
                .contains(offer.getId());
    }


    // =========================
    // CAMPAIGN REPOSITORY
    // =========================

    @Test
    void shouldFindCampaignsByStatusAndAdvertiser() {

        Offer offer = offerRepository.saveAndFlush(
                createOffer(30L, "Campaign offer", Niche.TECH)
        );

        Campaign active = createCampaign("Active campaign");
        Campaign draft = createCampaign("Draft campaign");

        offer.addCampaign(active);
        offer.addCampaign(draft);

        active.changeStatus(CampaignStatus.ACTIVE);

        campaignRepository.saveAndFlush(active);
        campaignRepository.saveAndFlush(draft);

        entityManager.flush();
        entityManager.clear();

        assertThat(campaignRepository.findByCampaignStatus(CampaignStatus.ACTIVE))
                .hasSize(1);

        assertThat(
                campaignRepository.findByOfferIdAndCampaignStatusAndIdNot(
                        offer.getId(),
                        CampaignStatus.ACTIVE,
                        draft.getId()
                )
        ).hasSize(1);

        assertThat(
                campaignRepository.findByOfferAdvertiserIdAndCampaignStatus(
                        30L,
                        CampaignStatus.ACTIVE
                )
        ).hasSize(1);
    }

    @Test
    void shouldRejectTwoActiveCampaignsForTheSameOffer() {

        Offer offer = offerRepository.saveAndFlush(
                createOffer(40L, "Unique campaign offer", Niche.TECH)
        );

        Campaign first = createCampaign("First campaign");
        Campaign second = createCampaign("Second campaign");

        offer.addCampaign(first);
        offer.addCampaign(second);

        first.changeStatus(CampaignStatus.ACTIVE);
        second.changeStatus(CampaignStatus.ACTIVE);

        campaignRepository.saveAndFlush(first);

        assertThatThrownBy(() ->
                campaignRepository.saveAndFlush(second)
        ).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldRejectZeroPercentPayoutAtDatabaseLevel() {

        Offer offer = offerRepository.saveAndFlush(
                createOffer(50L, "Payout offer", Niche.TECH)
        );

        Campaign campaign = new Campaign(
                "Invalid payout",
                LocalDate.now(),
                LocalDate.now().plusDays(10),
                new BigDecimal("1000"),
                PayoutModel.CPA_PERCENT,
                BigDecimal.ZERO
        );

        offer.addCampaign(campaign);

        assertThatThrownBy(() ->
                campaignRepository.saveAndFlush(campaign)
        ).isInstanceOf(DataIntegrityViolationException.class);
    }


    // =========================
    // PROFILE REPOSITORIES
    // =========================

    @Test
    void shouldPersistAdvertiserAndFindItThroughProfileRepository() {

        AdvertiserProfile advertiser = createAdvertiser(
                "advertiser@test.com",
                "Test company",
                Status.ACTIVE
        );

        AdvertiserProfile saved =
                advertiserRepository.saveAndFlush(advertiser);

        assertThat(profileRepository.existsByemail(saved.getEmail()))
                .isTrue();

        assertThat(advertiserRepository.findById(saved.getId()))
                .isPresent();
    }

    @Test
    void shouldPersistPublisherAndFindItThroughProfileRepository() {

        PublisherProfile publisher = new PublisherProfile();

        publisher.setEmail("publisher@test.com");
        publisher.setPassword(passwordEncoder.encode(TEST_PASSWORD));
        publisher.setFirstName("Redouane");
        publisher.setLastName("Benbrahim");
        publisher.setNiche(com.affiliatelink.profile.model.Niche.TECH);
        publisher.setBio("Java developer");
        publisher.setCountry("Morocco");

        PublisherProfile saved =
                publisherRepository.saveAndFlush(publisher);

        assertThat(profileRepository.existsByemail(saved.getEmail()))
                .isTrue();

        assertThat(publisherRepository.findById(saved.getId()))
                .isPresent();
    }


    // =========================
    // SERVICE INTEGRATION
    // =========================

    @Autowired
    private UserDetailsService userDetailsService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateAs(String email) {
        UserDetails user = userDetailsService.loadUserByUsername(email);
        var auth = new UsernamePasswordAuthenticationToken(
                user, null, user.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
    @Test

    void shouldCreateOfferAndCampaignWithRealDatabase() {

        AdvertiserProfile advertiser = createAdvertiser(
                "active@test.com",
                "Active company",
                Status.ACTIVE
        );
        advertiser = advertiserRepository.saveAndFlush(advertiser);
        authenticateAs(advertiser.getEmail());



        CreateOfferReq offerReq = new CreateOfferReq(
                advertiser.getId(),
                "Java course",
                "Learn Java and Spring",
                "https://example.com",
                Niche.TECH,
                Set.of("Java", "Spring")
        );

        var createdOffer = offerService.createOffer(offerReq);

        assertThat(createdOffer.id()).isNotNull();
        assertThat(createdOffer.tags())
                .containsExactlyInAnyOrder("java", "spring");

        CreateCampaignReq campaignReq = new CreateCampaignReq(
                "Summer campaign",
                LocalDate.now(),
                LocalDate.now().plusDays(20),
                new BigDecimal("1000"),
                PayoutModel.CPC,
                new BigDecimal("5")
        );

        var createdCampaign = campaignService.createCampaign(
                createdOffer.id(),
                campaignReq
        );

        assertThat(createdCampaign.id()).isNotNull();
        assertThat(createdCampaign.status())
                .isEqualTo(CampaignStatus.DRAFT);

        campaignService.changeStatus(
                createdCampaign.id(),
                CampaignStatus.ACTIVE
        );

        Campaign savedCampaign = campaignRepository
                .findById(createdCampaign.id())
                .orElseThrow();

        assertThat(savedCampaign.getCampaignStatus())
                .isEqualTo(CampaignStatus.ACTIVE);
    }


    // =========================
    // TEST HELPERS
    // =========================

    private AdvertiserProfile createAdvertiser(
            String email,
            String companyName,
            Status status
    ) {

        AdvertiserProfile advertiser = new AdvertiserProfile();

        advertiser.setEmail(email);
        advertiser.setPassword(passwordEncoder.encode(TEST_PASSWORD));
        advertiser.setCompanyName(companyName);
        advertiser.setSector("TECH");
        advertiser.setWebsite("https://example.com");

        if (status == Status.ACTIVE) {
            advertiser.changeStatus(Status.ACTIVE);
        }

        return advertiser;
    }

    private Offer createOffer(
            Long advertiserId,
            String title,
            Niche niche
    ) {

        Offer offer = new Offer();

        offer.setAdvertiserId(advertiserId);
        offer.setTitle(title);
        offer.setDescription("Integration test description");
        offer.setLandingUrl("https://example.com");
        offer.setNiche(niche);

        return offer;
    }

    private Campaign createCampaign(String name) {

        return new Campaign(
                name,
                LocalDate.now(),
                LocalDate.now().plusDays(10),
                new BigDecimal("1000"),
                PayoutModel.CPC,
                new BigDecimal("5")
        );
    }
}
