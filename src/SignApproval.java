
import enums.ApprovalStatus;
import enums.ReservationStatus;

public class SignApproval {

    private ApprovalStatus departmentHeadStatus;
    private ApprovalStatus deanStatus;
    private ApprovalStatus osaStatus;
    private ApprovalStatus registrarStatus;

    private ReservationStatus reservationStatus;
    private boolean requiresRegistrar;

    // Constructor
    public SignApproval(boolean requiresRegistrar) {
        this.requiresRegistrar = requiresRegistrar;

        departmentHeadStatus = ApprovalStatus.PENDING;
        deanStatus = ApprovalStatus.PENDING;
        osaStatus = ApprovalStatus.PENDING;

        registrarStatus = requiresRegistrar
                ? ApprovalStatus.PENDING
                : ApprovalStatus.NOT_REQUIRED;

        reservationStatus = ReservationStatus.PENDING_ENDORSEMENT;
    }

    // 1. Department Head endorsement
    public void approveDepartmentHead() {
        if (reservationStatus == ReservationStatus.PENDING_ENDORSEMENT) {

            departmentHeadStatus = ApprovalStatus.APPROVED;
            reservationStatus = ReservationStatus.PENDING_DEAN_APPROVAL;

            System.out.println("Department Head endorsement approved.");

        } else {
            System.out.println("Department Head endorsement is not currently pending.");
        }
    }

    // 2. Dean/Principal approval
    public void approveDean() {
        if (departmentHeadStatus == ApprovalStatus.APPROVED
                && reservationStatus == ReservationStatus.PENDING_DEAN_APPROVAL) {

            deanStatus = ApprovalStatus.APPROVED;
            reservationStatus = ReservationStatus.PENDING_OSA_APPROVAL;

            System.out.println("Dean/Principal approval granted.");

        } else {
            System.out.println("Department Head endorsement must be approved first.");
        }
    }

    // 3. OSA approval
    public void approveOSA() {
        if (deanStatus == ApprovalStatus.APPROVED
                && reservationStatus == ReservationStatus.PENDING_OSA_APPROVAL) {

            osaStatus = ApprovalStatus.APPROVED;

            if (requiresRegistrar) {
                reservationStatus = ReservationStatus.PENDING_REGISTRAR_CLEARANCE;
                System.out.println("OSA approval granted.");
                System.out.println("Waiting for Registrar clearance.");
            } else {
                reservationStatus = ReservationStatus.PENDING_PPA_PROCESSING;
                System.out.println("OSA approval granted.");
                System.out.println("Request forwarded to PPA processing.");
            }

        } else {
            System.out.println("Dean/Principal approval must be completed first.");
        }
    }

    // 4. Registrar clearance (classroom reservations only)
    public void approveRegistrar() {
        if (requiresRegistrar
                && osaStatus == ApprovalStatus.APPROVED
                && reservationStatus == ReservationStatus.PENDING_REGISTRAR_CLEARANCE) {

            registrarStatus = ApprovalStatus.APPROVED;
            reservationStatus = ReservationStatus.PENDING_PPA_PROCESSING;

            System.out.println("Registrar clearance granted.");
            System.out.println("Request forwarded to PPA processing.");

        } else {
            System.out.println("Registrar clearance is not currently required or pending.");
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

            case "osa":
                if (reservationStatus == ReservationStatus.PENDING_OSA_APPROVAL) {
                    osaStatus = ApprovalStatus.REJECTED;
                } else {
                    System.out.println("OSA approval is not currently pending.");
                    return;
                }
                break;

            case "registrar":
                if (requiresRegistrar
                        && reservationStatus == ReservationStatus.PENDING_REGISTRAR_CLEARANCE) {
                    registrarStatus = ApprovalStatus.REJECTED;
                } else {
                    System.out.println("Registrar clearance is not currently pending.");
                    return;
                }
                break;

            default:
                System.out.println("Unknown approving office.");
                return;
        }

        reservationStatus = ReservationStatus.DECLINED;

        System.out.println(approvingOffice + " rejected the reservation request.");
        System.out.println("Reservation status: DECLINED");
    }

    // Getters
    public ApprovalStatus getDepartmentHeadStatus() {
        return departmentHeadStatus;
    }

    public ApprovalStatus getDeanStatus() {
        return deanStatus;
    }

    public ApprovalStatus getOsaStatus() {
        return osaStatus;
    }

    public ApprovalStatus getRegistrarStatus() {
        return registrarStatus;
    }

    public ReservationStatus getReservationStatus() {
        return reservationStatus;
    }

    public boolean requiresRegistrar() {
        return requiresRegistrar;
    }
}
