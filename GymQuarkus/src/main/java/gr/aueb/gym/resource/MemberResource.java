package gr.aueb.gym.resource;

import gr.aueb.gym.domain.*;
import gr.aueb.gym.persistence.MemberRepository;
import gr.aueb.gym.persistence.PaymentRepository;
import gr.aueb.gym.persistence.RegisterRequestRepository;
import gr.aueb.gym.persistence.SubscriptionRepository;
import gr.aueb.gym.representation.MemberMapper;
import gr.aueb.gym.representation.MemberRepresentation;
import gr.aueb.gym.resource.dto.InvoiceResponse;
import gr.aueb.gym.resource.dto.SubscriptionRequest;
import gr.aueb.gym.resource.dto.SubscriptionResponse;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Path("members")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RequestScoped
public class MemberResource {

    @Inject
    MemberMapper memberMapper;

    @Inject
    MemberRepository memberRepository;

    @Inject
    SubscriptionRepository subscriptionRepository;

    @Inject
    PaymentRepository paymentRepository;

    @Inject
    RegisterRequestRepository registerRequestRepository;

    @GET
    public List<MemberRepresentation> listAll() {
        return memberMapper.toRepresentationList(memberRepository.listAll());
    }

    @GET
    @Path("/{id:[0-9]+}")
    public Response get(@PathParam("id") Long id) {
        Member member = memberRepository.findById(id);
        if (member == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(memberMapper.toRepresentation(member)).build();
    }

    @POST
    @Transactional
    public Response create(MemberRepresentation representation) {
        if (representation.email == null) {
            throw new RuntimeException();
        }

        Member member = memberMapper.toModel(representation);
        memberRepository.persist(member);

        RegisterRequest registerRequest = new RegisterRequest(
                LocalDateTime.now(),
                DecisionType.PENDING,
                member
        );
        member.addRegisterRequest(registerRequest);
        registerRequestRepository.persist(registerRequest);

        URI uri = UriBuilder.fromResource(MemberResource.class).path(String.valueOf(member.getId())).build();
        return Response.created(uri).entity(memberMapper.toRepresentation(member)).build();
    }

    @POST
    @Path("/{id:[0-9]+}/subscriptions")
    @Transactional
    public Response addSubscription(@PathParam("id") Long id, SubscriptionRequest request) {
        Member member = memberRepository.findById(id);
        if (member == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        Subscription subscription = new Subscription();
        subscription.setMember(member);
        subscription.setStartDate(request.startDate);
        subscription.setEndDate(request.endDate);
        subscription.setMonthlyFee(request.monthlyFee);
        subscription.setStatus(SubscriptionStatus.ACTIVE);

        if (!member.addSubscription(subscription)) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Could not add subscription (overlap or not accepted)").build();
        }

        subscriptionRepository.persist(subscription);

        SubscriptionResponse response = new SubscriptionResponse();
        response.id = subscription.getId();
        response.memberId = member.getId();
        response.startDate = subscription.getStartDate();
        response.endDate = subscription.getEndDate();
        response.status = subscription.getStatus().name();
        response.monthlyFee = subscription.getMonthlyFee();

        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @GET
    @Path("/{id:[0-9]+}/subscriptions")
    public List<SubscriptionResponse> getSubscriptions(@PathParam("id") Long id) {
        Member member = memberRepository.findById(id);
        if (member == null) {
            throw new NotFoundException();
        }

        return member.getSubscriptions().stream().map(s -> {
            SubscriptionResponse response = new SubscriptionResponse();
            response.id = s.getId();
            response.memberId = member.getId();
            response.startDate = s.getStartDate();
            response.endDate = s.getEndDate();
            response.status = s.getStatus().name();
            response.monthlyFee = s.getMonthlyFee();
            return response;
        }).collect(Collectors.toList());
    }

    @GET
    @Path("/{id:[0-9]+}/invoices")
    public List<InvoiceResponse> getInvoices(@PathParam("id") Long id) {
        Member member = memberRepository.findById(id);
        if (member == null) {
            throw new NotFoundException();
        }

        // We assume payments represent invoices here
        List<Payment> payments = paymentRepository.list("member", member);
        
        List<InvoiceResponse> invoices = new ArrayList<>();
        for (Payment payment : payments) {
            InvoiceResponse invoice = calculateInvoiceBreakdown(member, payment.getMonth());
            invoice.status = payment.getPaymentStatus().name();
            invoices.add(invoice);
        }
        
        return invoices;
    }

    private InvoiceResponse calculateInvoiceBreakdown(Member member, LocalDate month) {
        InvoiceResponse invoice = new InvoiceResponse();
        invoice.month = month;
        invoice.baseFee = BigDecimal.ZERO;
        invoice.groupFees = BigDecimal.ZERO;
        invoice.noShowFees = BigDecimal.ZERO;
        invoice.totalAmount = BigDecimal.ZERO;

        LocalDate startOfMonth = month.withDayOfMonth(1);
        LocalDate endOfMonth = month.withDayOfMonth(month.lengthOfMonth());

        Set<Subscription> activeSubs = member.getSubscriptions().stream()
                .filter(s -> !(s.getStartDate().isAfter(endOfMonth) || s.getEndDate().isBefore(startOfMonth)))
                .collect(Collectors.toSet());

        for (Subscription sub : activeSubs) {
            if (sub.getMonthlyFee() != null) {
                invoice.baseFee = invoice.baseFee.add(sub.getMonthlyFee());
            }

            for (GroupClassSubscription gcs : sub.getGroupSubscriptions()) {
                if (gcs instanceof GroupMonthlySubscription gms) {
                    invoice.groupFees = invoice.groupFees.add(gms.getMonthlyFee());
                } else if (gcs instanceof PayPerAttendanceSubscription ppas) {
                    for (Booking booking : member.getBookings()) {
                        if (booking.getGroupSession() != null && booking.getGroupSession().getGroupClass().equals(ppas.getGroupClass())) {
                            LocalDate sessionDate = booking.getGroupSession().getDate();
                            if (sessionDate.getMonth() == month.getMonth() && sessionDate.getYear() == month.getYear()) {
                                AttendanceRecord record = booking.getAttendanceRecord();
                                if (record != null) {
                                    if (record.getAttendanceStatus() == AttendanceStatus.ATTENDED) {
                                        invoice.groupFees = invoice.groupFees.add(ppas.getAttendanceFee() != null ? ppas.getAttendanceFee() : BigDecimal.ZERO);
                                    } else if (record.getAttendanceStatus() == AttendanceStatus.NO_SHOW) {
                                        invoice.noShowFees = invoice.noShowFees.add(ppas.getNoShowFee() != null ? ppas.getNoShowFee() : BigDecimal.ZERO);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        invoice.totalAmount = invoice.baseFee.add(invoice.groupFees).add(invoice.noShowFees);
        return invoice;
    }
}
