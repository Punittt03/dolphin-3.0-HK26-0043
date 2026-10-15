const functions = require("firebase-functions");
const admin = require("firebase-admin");
const nodemailer = require("nodemailer");

admin.initializeApp();

// Configure SMTP transport (e.g., SendGrid, Gmail App Password, or Mailgun)
const transporter = nodemailer.createTransport({
  service: "gmail",
  auth: {
    user: process.env.SMTP_EMAIL || "alerts@safesignal.app",
    pass: process.env.SMTP_PASSWORD || "your-app-password",
  },
});

/**
 * Triggered automatically when an SOS alert writes to /email_triggers/{alertId}
 */
exports.sendEmergencyAlertEmail = functions.database
  .ref("/email_triggers/{alertId}")
  .onCreate(async (snapshot, context) => {
    const alertData = snapshot.val();
    const alertId = context.params.alertId;

    if (!alertData) {
      console.log(`No data for alert ID ${alertId}`);
      return null;
    }

    const { userName, locationLink, webTrackingUrl, familyEmails } = alertData;

    if (!familyEmails || familyEmails.length === 0) {
      console.log(`No family email addresses registered for alert ${alertId}`);
      return null;
    }

    const emailSubject = `🚨 EMERGENCY SOS: ${userName || "Your Family Member"} Needs Urgent Help!`;
    const emailHtml = `
      <div style="font-family: Arial, sans-serif; background-color: #0b0e14; color: #ffffff; padding: 24px; border-radius: 12px; max-width: 600px;">
        <div style="background-color: #ff2a55; color: #ffffff; padding: 12px 16px; border-radius: 8px; font-weight: bold; font-size: 16px; text-align: center;">
          🚨 CRITICAL DISTRESS SIGNAL DETECTED
        </div>
        
        <h2 style="color: #f0f6fc; margin-top: 20px;">Urgent Assistance Required</h2>
        <p style="color: #8b949e; font-size: 15px; line-height: 1.5;">
          <strong>${userName || "SafeSignal User"}</strong> has triggered an emergency SOS. Their phone is streaming live GPS breadcrumbs and recording video/audio evidence.
        </p>

        <div style="background-color: #161b22; border: 1px solid #30363d; border-radius: 8px; padding: 16px; margin: 20px 0;">
          <p style="margin: 0 0 8px 0; font-size: 14px; color: #f0f6fc;">
            <strong>Alert ID:</strong> <span style="color: #ffb800;">#${alertId}</span>
          </p>
          <p style="margin: 0; font-size: 14px; color: #f0f6fc;">
            <strong>Timestamp:</strong> ${new Date().toUTCString()}
          </p>
        </div>

        <div style="text-align: center; margin: 24px 0;">
          <a href="${webTrackingUrl}" style="background-color: #00e676; color: #0b0e14; padding: 14px 24px; border-radius: 8px; font-weight: bold; text-decoration: none; display: inline-block; font-size: 15px;">
            🛰️ OPEN LIVE GPS TRACKING MAP
          </a>
        </div>

        <p style="text-align: center;">
          <a href="${locationLink}" style="color: #ffb800; font-size: 13px; text-decoration: underline;">
            Open initial point in Google Maps &rarr;
          </a>
        </p>

        <hr style="border: 0; border-top: 1px solid #30363d; margin: 24px 0;" />
        <p style="color: #8b949e; font-size: 11px; text-align: center;">
          SafeSignal Active Personal Protection • Automatic Emergency Broadcast
        </p>
      </div>
    `;

    const mailOptions = {
      from: `"SafeSignal Emergency Alert" <${process.env.SMTP_EMAIL || "alerts@safesignal.app"}>`,
      to: familyEmails.join(", "),
      subject: emailSubject,
      html: emailHtml,
    };

    try {
      await transporter.sendMail(mailOptions);
      console.log(`Emergency email successfully dispatched to: ${familyEmails.join(", ")}`);
      return snapshot.ref.update({ emailDispatched: true, dispatchedAt: Date.now() });
    } catch (error) {
      console.error("Failed to send emergency alert email:", error);
      return snapshot.ref.update({ emailError: error.message });
    }
  });
