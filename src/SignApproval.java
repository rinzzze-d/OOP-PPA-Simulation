
import enums.ApprovalStatus;
import enums.ReservationStatus;

public class SignApproval {

    private ApprovalStatus departmentHeadStatus;
    private ApprovalStatus deanStatus;
    private ApprovalStatus registrarStatus;
    private ApprovalStatus osaStatus;

    private ReservationStatus reservationStatus;
    private boolean requiresRegistrar;

    // Constructor
    public SignApproval(boolean requiresRegistrar) {
        this.requiresRegistrar = requiresRegistrar;

        departmentHeadStatus = ApprovalStatus.PENDING;
        deanStatus = ApprovalStatus.PENDING;
        registrarStatus = requiresRegistrar
                ? ApprovalStatus.PENDING
                : ApprovalStatus.APPROVED;
        osaStatus = ApprovalStatus.PENDING;

        reservationStatus = ReservationStatus.PENDING_ENDORSEMENT;
    }

    // Department Head endorsement
    public void approveDepartmentHead() {
        if (reservationStatus == ReservationStatus.PENDING_ENDORSEMENT) {
            departmentHeadStatus = ApprovalStatus.APPROVED;
            reservationStatus = ReservationStatus.PENDING_DEAN_APPROVAL;

            System.out.println("Department Head endorsement approved.");
        } else {
            System.out.println("Department Head endorsement is not currently pending.");
        }
    }

    // Dean/Principal approval
    public void approveDean() {
        if (departmentHeadStatus == ApprovalStatus.APPROVED
                && reservationStatus == ReservationStatus.PENDING_DEAN_APPROVAL) {

            deanStatus = ApprovalStatus.APPROVED;

            if (requiresRegistrar) {
                System.out.println("Dean/Principal approval granted.");
                System.out.println("Waiting for Registrar clearance.");
            } else {
                reservationStatus = ReservationStatus.PENDING_OSA_APPROVAL;
                System.out.println("Dean/Principal approval granted.");
            }

        } else {
            System.out.println("Department Head endorsement must be approved first.");
        }
    }

    // Registrar clearance for classroom reservations
    public void approveRegistrar() {
        if (requiresRegistrar
                && deanStatus == ApprovalStatus.APPROVED
                && reservationStatus == ReservationStatus.PENDING_DEAN_APPROVAL) {

            registrarStatus = ApprovalStatus.APPROVED;
            reservationStatus = ReservationStatus.PENDING_OSA_APPROVAL;

            System.out.println("Registrar clearance granted.");
        } else {
            System.out.println("Registrar clearance is not currently required or pending.");
        }
    }

    // OSA final approval
    public void approveOSA() {
        boolean previousApprovalsComplete =
                departmentHeadStatus == ApprovalStatus.APPROVED
                && deanStatus == ApprovalStatus.APPROVED
                && registrarStatus == ApprovalStatus.APPROVED;

        if (previousApprovalsComplete
                && reservationStatus == ReservationStatus.PENDING_OSA_APPROVAL) {

            osaStatus = ApprovalStatus.APPROVED;
            reservationStatus = ReservationStatus.PENDING_PPA_PROCESSING;

            System.out.println("OSA final approval granted.");
            System.out.println("Request forwarded to PPA processing.");

        } else {
            System.out.println("Previous approvals must be completed first.");
        }
    }

    // Reject an approval
    public void rejectApproval(String approvingOffice) {

        if (approvingOffice == null) {
            System.out.println("Invalid approving office.");
            return;
        }

        switch (approvingOffice.toLowerCase()) {

            case "department head":
                if (reservationStatus == ReservationStatus.PENDING_ENDORSEMENT) {
                    departmentHeadStatus = ApprovalStatus.REJECTED;
                } else {
                    System.out.println("Department Head approval is not currently pending.");
                    return;
                }
                break;

            case "dean":
            case "principal":
                if (reservationStatus == ReservationStatus.PENDING_DEAN_APPROVAL) {
                    deanStatus = ApprovalStatus.REJECTED;
                } else {
                    System.out.println("Dean/Principal approval is not currently pending.");
                    return;
                }
                break;

            case "registrar":
                if (requiresRegistrar
                        && deanStatus == ApprovalStatus.APPROVED
                        && reservationStatus == ReservationStatus.PENDING_DEAN_APPROVAL) {
                    registrarStatus = ApprovalStatus.REJECTED;
                } else {
                    System.out.println("Registrar clearance is not currently pending.");
                    return;
                }
                break;

            case "osa":
                if (reservationStatus == ReservationStatus.PENDING_OSA_APPROVAL) {
                    osaStatus = ApprovalStatus.REJECTED;
                } else {
                    System.out.println("OSA approval is not currently pending.");
                    return;
                }
                break;

            default:
                System.out.println("Unknown approving office.");
                return;
        }

        reservationStatus = ReservationStatus.DECLINED;

        System.out.println(approvingOffice + " rejected the request.");
        System.out.println("Reservation status: DECLINED");
    }

    // Getters
    public ApprovalStatus getDepartmentHeadStatus() {
        return departmentHeadStatus;
    }

    public ApprovalStatus getDeanStatus() {
        return deanStatus;
    }

    public ApprovalStatus getRegistrarStatus() {
        return registrarStatus;
    }

    public ApprovalStatus getOsaStatus() {
        return osaStatus;
    }

    public ReservationStatus getReservationStatus() {
        return reservationStatus;
    }

    public boolean requiresRegistrar() {
        return requiresRegistrar;
    }
}
