using System.Windows;
using System.Windows.Controls;
using System.Windows.Media;
using Ostalaritza_aplikazioa.Leihoak.Orriak;

namespace Ostalaritza_aplikazioa
{
    /// <summary>
    /// Aplikazioaren leiho nagusiaren kodea.
    /// </summary>
    public partial class MainWindow : Window
    {
        public MainWindow()
        {
            InitializeComponent();

            // Hasierako orria kargatu.
            OrriaKargatu(new Hasiera());

            // Hasierako menuko botoia nabarmendu.
            MenuBotoiaHautatu(HasieraButton);
        }

        /// <summary>
        /// Aukeratutako orria edukien markoan kargatzen du.
        /// </summary>
        private void OrriaKargatu(Page orria)
        {
            EdukiFrame.Navigate(orria);
        }


        /// <summary>
        /// Aukeratutako menu-botoia nabarmentzen du.
        /// </summary>
        private void MenuBotoiaHautatu(Button aukeratua)
        {
            // Menu-botoi guztiak estilo arruntera itzultzen ditu.
            HasieraButton.Style = (Style)FindResource("MenuButtonStyle");
            SalmentakButton.Style = (Style)FindResource("MenuButtonStyle");
            BiltegiaButton.Style = (Style)FindResource("MenuButtonStyle");
            HornitzaileakButton.Style = (Style)FindResource("MenuButtonStyle");
            LangileakButton.Style = (Style)FindResource("MenuButtonStyle");
            FakturazioaButton.Style = (Style)FindResource("MenuButtonStyle");
            EskaerakButton.Style = (Style)FindResource("MenuButtonStyle");

            // Aukeratutako botoiari estilo nabarmendua aplikatzen dio.
            aukeratua.Style = (Style)FindResource("MenuSelectedStyle");
        }


        /// <summary>
        /// Hasierako orria erakusten du.
        /// </summary>
        private void HasieraButton_Click(object sender, RoutedEventArgs e)
        {
            OrriaKargatu(new Hasiera());
            MenuBotoiaHautatu(HasieraButton);
        }

        /// <summary>
        /// Salmenten orria erakusten du.
        /// </summary>
        private void SalmentakButton_Click(object sender, RoutedEventArgs e)
        {
            OrriaKargatu(new Salmentak());
            MenuBotoiaHautatu(SalmentakButton);
        }

        /// <summary>
        /// Biltegiaren orria erakusten du.
        /// </summary>
        private void BiltegiaButton_Click(object sender, RoutedEventArgs e)
        {
            OrriaKargatu(new Biltegia());
            MenuBotoiaHautatu(BiltegiaButton);
        }

        /// <summary>
        /// Hornitzaileen orria erakusten du.
        /// </summary>
        private void HornitzaileakButton_Click(object sender, RoutedEventArgs e)
        {
            OrriaKargatu(new Hornitzaileak());
            MenuBotoiaHautatu(HornitzaileakButton);
        }

        /// <summary>
        /// Langileen orria erakusten du.
        /// </summary>
        private void LangileakButton_Click(object sender, RoutedEventArgs e)
        {
            OrriaKargatu(new Langileak());
            MenuBotoiaHautatu(LangileakButton);
        }


        /// <summary>
        /// Fakturazioaren orria erakusten du.
        /// </summary>
        private void FakturazioaButton_Click(object sender, RoutedEventArgs e)
        {
            OrriaKargatu(new Fakturazioa());
            MenuBotoiaHautatu(FakturazioaButton);
        }


        /// <summary>
        /// Eskaeren orria erakusten du.
        /// </summary>
        private void EskaerakButton_Click(object sender, RoutedEventArgs e)
        {
            OrriaKargatu(new Eskaerak());
            MenuBotoiaHautatu(EskaerakButton);
        }


    }
}