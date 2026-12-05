{
  description = "Teman Sehat: development shell for building the Android app";

  inputs.nixpkgs.url = "github:NixOS/nixpkgs/nixpkgs-unstable";

  outputs = { self, nixpkgs }:
    let
      systems = [ "aarch64-darwin" "x86_64-darwin" "x86_64-linux" "aarch64-linux" ];
      forAllSystems = f: nixpkgs.lib.genAttrs systems (system: f nixpkgs.legacyPackages.${system});
    in
    {
      devShells = forAllSystems (pkgs: {
        default = pkgs.mkShell {
          packages = [ pkgs.jdk21 ];
          shellHook = ''
            export JAVA_HOME=${pkgs.jdk21.home}
            # The Android SDK is installed outside Nix (Android Studio or the android CLI).
            if [ -z "''${ANDROID_HOME:-}" ]; then
              if [ -d "$HOME/Library/Android/sdk" ]; then
                export ANDROID_HOME="$HOME/Library/Android/sdk"
              elif [ -d "$HOME/Android/Sdk" ]; then
                export ANDROID_HOME="$HOME/Android/Sdk"
              fi
            fi
          '';
        };
      });
    };
}
