class TraktAverage < Formula
  desc "Average your rated Trakt episodes per season and show, and write them back"
  homepage "https://github.com/engeld/trakt-average"
  url "https://github.com/engeld/trakt-average/releases/download/v0.0.7/traktaverage-v0.0.7.jar"
  sha256 "ea9f4a25a2cb32b265ccfb34049535992b17fe2671443d7dc5eef4bc8e36e1ec"

  depends_on "openjdk"

  def install
    libexec.install Dir["traktaverage-*.jar"].first => "traktaverage.jar"
    bin.write_jar_script libexec/"traktaverage.jar", "traktaverage"
  end

  test do
    assert_match "Usage: traktaverage", shell_output("#{bin}/traktaverage --help")
  end
end
